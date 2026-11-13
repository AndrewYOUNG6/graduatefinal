# StyleLab AutoDL Worker

Worker 只调用 Spring Boot，不连接 TiDB。后端提供任务领取、心跳、输入图片下载、结果上传、完成和失败接口。

## 本机演示

默认 H2 配置启用 `LocalMockWorker`，任务约 2 秒后完成，并把内容图作为演示结果。该模式用于验证完整业务链路，不代表真实 StyleID 推理。

## AutoDL 真实推理

TiDB Profile 默认关闭本机模拟 Worker。在 AutoDL 设置 `STYLELAB_SERVER_URL`、`STYLELAB_WORKER_TOKEN`、`STYLELAB_WORKER_ID` 和 `STYLEID_COMMAND`，然后执行：

```bash
pip install -r requirements.txt
python worker.py
```

`STYLEID_COMMAND` 示例：

```text
python /root/StyleID/infer.py --content {content} --style {style} --output {output}
```

必须替换为最终复现代码的真实单图推理命令。未配置时 Worker 会明确回传 `STYLEID_FAILED`，不会假装生成成功。
