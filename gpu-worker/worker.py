import json
import os
import pathlib
import subprocess
import sys
import tempfile
import threading
import time
import requests

BASE_URL = os.environ.get("STYLELAB_SERVER_URL", "http://127.0.0.1:8080").rstrip("/")
TOKEN = os.environ.get("STYLELAB_WORKER_TOKEN", "stylelab-worker-dev")
WORKER_ID = os.environ.get("STYLELAB_WORKER_ID", "autodl-styleid-1")
STYLEID_ROOT = pathlib.Path(os.environ.get("STYLEID_ROOT", "/root/autodl-tmp/stylelab/StyleID"))
STYLEID_PYTHON = os.environ.get("STYLEID_PYTHON", sys.executable)
STYLEID_INFER_SCRIPT = pathlib.Path(os.environ.get("STYLEID_INFER_SCRIPT", pathlib.Path(__file__).with_name("styleid_infer.py")))
STYLEID_WORK_ROOT = os.environ.get("STYLEID_WORK_ROOT", "/root/autodl-tmp/stylelab/worker-tmp")
TEMPLATE_STYLE_DIR = pathlib.Path(os.environ.get("STYLELAB_TEMPLATE_STYLE_DIR", "/root/autodl-tmp/stylelab/template-styles"))
HEADERS = {"X-Worker-Token": TOKEN}
SUPPORTED_PARAM_CONTRACTS = {"1.0"}
SUPPORTED_MODEL_VERSIONS = {"StyleID-d4ea655-sd-v1-4"}


class WorkerTaskError(RuntimeError):
    def __init__(self, code, message):
        super().__init__(message)
        self.code = code

def api(method, path, **kwargs):
    response = requests.request(method, BASE_URL + path, headers={**HEADERS, **kwargs.pop("headers", {})}, timeout=120, **kwargs)
    response.raise_for_status()
    body = response.json()
    if body.get("code") != 0:
        raise RuntimeError(body.get("message", "worker api failed"))
    return body.get("data")

def download(resource_id, target):
    response = requests.get(f"{BASE_URL}/api/worker/files/{resource_id}", headers=HEADERS, timeout=120)
    response.raise_for_status()
    target.write_bytes(response.content)

def template_style(template_id):
    if not template_id:
        raise RuntimeError("模板任务缺少 templateId")
    for suffix in (".png", ".jpg", ".jpeg", ".webp"):
        candidate = TEMPLATE_STYLE_DIR / f"{template_id}{suffix}"
        if candidate.is_file():
            return candidate
    raise RuntimeError(f"模板 {template_id} 缺少参考风格图，请放入 {TEMPLATE_STYLE_DIR}")

def template_reference_image(job):
    snapshot = job.get("paramSnapshot")
    if isinstance(snapshot, str):
        try:
            snapshot = json.loads(snapshot)
        except json.JSONDecodeError:
            return None
    if not isinstance(snapshot, dict):
        return None
    return snapshot.get("templateReferenceImageId")


def inference_parameters(job):
    snapshot = job.get("paramSnapshot")
    if isinstance(snapshot, str):
        try:
            snapshot = json.loads(snapshot)
        except json.JSONDecodeError as exc:
            raise WorkerTaskError("INVALID_PARAM_SNAPSHOT", "任务参数快照不是有效JSON") from exc
    if not isinstance(snapshot, dict):
        raise WorkerTaskError("INVALID_PARAM_SNAPSHOT", "任务缺少结构化参数快照")
    if snapshot.get("contractVersion") not in SUPPORTED_PARAM_CONTRACTS:
        raise WorkerTaskError("UNSUPPORTED_PARAM_CONTRACT", "Worker不支持该参数协议版本")
    if snapshot.get("modelVersion") not in SUPPORTED_MODEL_VERSIONS:
        raise WorkerTaskError("UNSUPPORTED_MODEL_VERSION", "Worker不支持该模型版本")
    if snapshot.get("strength") != job.get("strength"):
        raise WorkerTaskError("INVALID_PARAM_SNAPSHOT", "任务强度与参数快照不一致")
    parameters = snapshot.get("parameters")
    if not isinstance(parameters, dict):
        raise WorkerTaskError("INVALID_PARAM_SNAPSHOT", "参数快照缺少parameters")
    try:
        gamma = float(parameters["gamma"])
        temperature = float(parameters["temperature"])
        ddim_inv_steps = int(parameters["ddimInvSteps"])
    except (KeyError, TypeError, ValueError) as exc:
        raise WorkerTaskError("INVALID_PARAM_SNAPSHOT", "参数快照缺少gamma、temperature或ddimInvSteps") from exc
    if not 0 < gamma <= 1:
        raise WorkerTaskError("INVALID_PARAM_SNAPSHOT", "gamma必须在(0,1]范围")
    if not 0 < temperature <= 10:
        raise WorkerTaskError("INVALID_PARAM_SNAPSHOT", "temperature必须在(0,10]范围")
    if not 1 <= ddim_inv_steps <= 200:
        raise WorkerTaskError("INVALID_PARAM_SNAPSHOT", "ddimInvSteps必须在1到200范围")
    return gamma, temperature, ddim_inv_steps

def infer(job, content, style, output):
    if not STYLEID_INFER_SCRIPT.is_file():
        raise RuntimeError(f"单图推理适配器不存在: {STYLEID_INFER_SCRIPT}")
    gamma, temperature, ddim_inv_steps = inference_parameters(job)
    command = [
        STYLEID_PYTHON,
        "-u",
        str(STYLEID_INFER_SCRIPT),
        "--styleid-root",
        str(STYLEID_ROOT),
        "--content",
        str(content),
        "--style",
        str(style),
        "--output",
        str(output),
        "--strength",
        job.get("strength") or "medium",
        "--gamma",
        str(gamma),
        "--temperature",
        str(temperature),
        "--ddim-inv-steps",
        str(ddim_inv_steps),
        "--work-root",
        STYLEID_WORK_ROOT,
    ]
    subprocess.run(command, check=True)
    if not output.exists():
        raise RuntimeError("StyleID 没有生成结果文件")

def upload(job_id, path):
    with path.open("rb") as stream:
        return api("POST", f"/api/worker/jobs/{job_id}/files?workerId={WORKER_ID}", files={"file": (path.name, stream, "image/png")})["id"]

def keep_lease(job_id, stop_event):
    while not stop_event.wait(30):
        try:
            api("POST", f"/api/worker/jobs/{job_id}/heartbeat", json={"workerId": WORKER_ID, "progress": 60})
        except Exception as exc:
            print(f"heartbeat warning: {exc}", flush=True)

def process(job):
    with tempfile.TemporaryDirectory(prefix="stylelab-") as directory:
        root = pathlib.Path(directory)
        content, output = root / "content.png", root / "result.png"
        download(job["contentImageId"], content)
        if job.get("styleImageId"):
            style = root / "style.png"
            download(job["styleImageId"], style)
        else:
            reference_id = template_reference_image(job)
            if reference_id:
                style = root / "template-reference.png"
                download(reference_id, style)
            else:
                style = template_style(job.get("templateId"))
        api("POST", f"/api/worker/jobs/{job['id']}/heartbeat", json={"workerId": WORKER_ID, "progress": 35})
        stop_event = threading.Event()
        heartbeat = threading.Thread(target=keep_lease, args=(job["id"], stop_event), daemon=True)
        heartbeat.start()
        try:
            infer(job, content, style, output)
        finally:
            stop_event.set()
            heartbeat.join(timeout=2)
        api("POST", f"/api/worker/jobs/{job['id']}/heartbeat", json={"workerId": WORKER_ID, "progress": 90})
        result_id = upload(job["id"], output)
        api("POST", f"/api/worker/jobs/{job['id']}/complete", json={"workerId": WORKER_ID, "resultImageId": result_id})

def main():
    while True:
        try:
            job = api("POST", f"/api/worker/jobs/claim?workerId={WORKER_ID}")
            if not job:
                time.sleep(3)
                continue
            try:
                process(job)
            except Exception as exc:
                error_code = exc.code if isinstance(exc, WorkerTaskError) else "STYLEID_FAILED"
                api("POST", f"/api/worker/jobs/{job['id']}/fail", json={"workerId": WORKER_ID, "errorCode": error_code, "errorMessage": str(exc)[:240]})
        except Exception as exc:
            print(f"worker error: {exc}", flush=True)
            time.sleep(5)

if __name__ == "__main__":
    main()
