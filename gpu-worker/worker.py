import os
import pathlib
import subprocess
import tempfile
import time
import requests

BASE_URL = os.environ.get("STYLELAB_SERVER_URL", "http://127.0.0.1:8080").rstrip("/")
TOKEN = os.environ.get("STYLELAB_WORKER_TOKEN", "stylelab-worker-dev")
WORKER_ID = os.environ.get("STYLELAB_WORKER_ID", "autodl-styleid-1")
STYLEID_COMMAND = os.environ.get("STYLEID_COMMAND", "")
HEADERS = {"X-Worker-Token": TOKEN}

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

def infer(content, style, output):
    if not STYLEID_COMMAND:
        raise RuntimeError("STYLEID_COMMAND 未配置，AutoDL 上请指向真实 StyleID 推理命令")
    command = STYLEID_COMMAND.format(content=content, style=style or "", output=output)
    subprocess.run(command, shell=True, check=True)
    if not output.exists():
        raise RuntimeError("StyleID 没有生成结果文件")

def upload(job_id, path):
    with path.open("rb") as stream:
        return api("POST", f"/api/worker/jobs/{job_id}/files?workerId={WORKER_ID}", files={"file": (path.name, stream, "image/png")})["id"]

def process(job):
    with tempfile.TemporaryDirectory(prefix="stylelab-") as directory:
        root = pathlib.Path(directory)
        content, output = root / "content.png", root / "result.png"
        style = root / "style.png" if job.get("styleImageId") else None
        download(job["contentImageId"], content)
        if style: download(job["styleImageId"], style)
        api("POST", f"/api/worker/jobs/{job['id']}/heartbeat", json={"workerId": WORKER_ID, "progress": 35})
        infer(content, style, output)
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
                api("POST", f"/api/worker/jobs/{job['id']}/fail", json={"workerId": WORKER_ID, "errorCode": "STYLEID_FAILED", "errorMessage": str(exc)[:240]})
        except Exception as exc:
            print(f"worker error: {exc}", flush=True)
            time.sleep(5)

if __name__ == "__main__":
    main()
