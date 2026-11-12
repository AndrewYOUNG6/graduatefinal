# AutoDL GPU Worker

本目录用于在 AutoDL 上运行按需推理 Worker。

职责：

1. 使用独立 Worker Token 向 FastAPI 领取任务。
2. 下载内容图、风格图和参数快照。
3. 调用 `research/styleid` 封装的推理适配器。
4. 上传结果并回传成功或失败状态。
5. 定期发送心跳，支持任务租约超时恢复。

Worker 不连接 TiDB Cloud，不保存唯一数据，也不向小程序暴露 AutoDL 地址。
