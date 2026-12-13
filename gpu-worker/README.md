# StyleLab AutoDL Worker

Worker 只调用 Spring Boot API，不直接连接 TiDB。后端负责持久化任务状态，Worker 负责领取任务、下载输入图、调用 StyleID、上传结果并回传完成或失败状态。

## 当前状态

- `styleid_infer.py` 已提供稳定的单图输入/单图输出接口，不再依赖字符串拼接的 shell 命令。
- `worker.py` 已接通现有 `/api/worker` 领取、心跳、文件下载、结果上传、完成和失败接口。
- 自定义模式直接使用用户上传的风格图。
- 模板模式优先根据任务参数快照中的 `templateReferenceImageId` 从 Spring Boot 受控接口下载参考图；旧任务没有该字段时才回退到 `STYLELAB_TEMPLATE_STYLE_DIR/<templateId>.(png|jpg|jpeg|webp)`。
- 默认关闭 StyleID 的 `precomputed_feats`，防止每张输入产生数 GB 中间文件。

## Worker任务参数契约

Spring Boot领取接口返回结构化的 `paramSnapshot`，Worker必须使用快照中的实际参数，不允许仅凭强度名称自行决定参数：

```json
{
  "contractVersion": "1.0",
  "strength": "medium",
  "modelVersion": "StyleID-d4ea655-sd-v1-4",
  "configVersion": "custom-1.0",
  "parameters": {
    "gamma": 0.75,
    "temperature": 1.5,
    "ddimInvSteps": 50
  }
}
```

快照缺失、字段不完整、任务强度不一致或参数越界时，Worker回传 `INVALID_PARAM_SNAPSHOT`，不会静默降级为默认参数。不支持的协议或模型版本分别返回 `UNSUPPORTED_PARAM_CONTRACT`、`UNSUPPORTED_MODEL_VERSION`。

## AutoDL 独立验证单图适配器

把发布包上传到 `/root/autodl-tmp/stylelab` 并解压，得到 `/root/autodl-tmp/stylelab/gpu-worker`，然后执行：

```bash
source /root/miniconda3/etc/profile.d/conda.sh
conda activate /root/autodl-tmp/conda-envs/StyleID

python /root/autodl-tmp/stylelab/gpu-worker/styleid_infer.py \
  --styleid-root /root/autodl-tmp/stylelab/StyleID \
  --content /root/autodl-tmp/stylelab/StyleID/data/cnt/00.png \
  --style /root/autodl-tmp/stylelab/StyleID/data/sty/00.png \
  --strength medium \
  --output /root/autodl-tmp/stylelab/outputs/adapter-smoke.png \
  --work-root /root/autodl-tmp/stylelab/worker-tmp
```

也可以直接执行随包提供的 `bash smoke-autodl.sh`。成功时会输出结果图 SHA-256 和 `StyleLab adapter smoke test: OK`。

| 强度 | gamma | T | 状态 |
|---|---:|---:|---|
| weak | 0.85 | 1.5 | 待实验标定 |
| medium | 0.75 | 1.5 | 官方默认参数已复现 |
| strong | 0.30 | 1.5 | 官方高风格保真参数已复现 |

## 启动真实 Worker

```bash
cd /root/autodl-tmp/stylelab/gpu-worker
pip install -r requirements.txt

export STYLELAB_SERVER_URL=https://你的后端公网地址
export STYLELAB_WORKER_TOKEN=请替换为随机长字符串
export STYLELAB_WORKER_ID=autodl-styleid-1
export STYLEID_ROOT=/root/autodl-tmp/stylelab/StyleID
export STYLEID_PYTHON=/root/autodl-tmp/conda-envs/StyleID/bin/python
export STYLEID_WORK_ROOT=/root/autodl-tmp/stylelab/worker-tmp
export STYLELAB_TEMPLATE_STYLE_DIR=/root/autodl-tmp/stylelab/template-styles

python -u worker.py
```

`STYLELAB_SERVER_URL` 必须能从 AutoDL 访问。本地电脑的 `127.0.0.1:8080` 对 AutoDL 不可见，系统联调阶段需要临时公网服务器或安全隧道。

## 本地演示与测试

默认 H2 配置可启用 `LocalMockWorker`，用于验证小程序、Spring Boot 和管理端业务链路，不代表真实 StyleID 推理。

```bash
cd gpu-worker
python -m unittest discover -s tests -v
```
