# StyleID 论文复现与实验

本目录用于复现 CVPR 2024 StyleID，并完成毕业论文所需的参数实验和结果评估。

计划内容：

- 固定官方代码提交号与环境版本。
- 复现官方定性结果。
- 查询保留系数、注意力温度和采样配置实验。
- 内容保持、风格表现、耗时和显存占用记录。
- 标定轻柔、均衡、浓郁三级参数。
- 提供稳定的单次推理 Python 接口供 `gpu-worker` 调用。

模型权重、数据集和实验输出不得提交 Gitee。

## 2026-11-25 复现基线

- 官方仓库提交：`d4ea655dc1f7b19e0eac9553ad087132d18bb96f`。
- GPU：RTX 3090 24GB；PyTorch 1.11.0；CUDA Runtime 11.3。
- Stable Diffusion v1.4 与 `openai/clip-vit-large-patch14` 均完成哈希校验并使用本地缓存。
- 官方样例 `data/cnt/00.png + data/sty/00.png` 运行成功。
- `gamma=0.75, T=1.5`：反演 8.0262 秒，总推理 11.0567 秒。
- `gamma=0.30, T=1.5`：反演 8.0191 秒，总推理 11.0003 秒。
- 两组任务均为 50 步 DDIM inversion + 50 步 DDIM sampling，退出码为 0。
- 证据包本地 SHA-256：`0b1521b940340da928980266b4142b560e8b18eb368f58bc68d99b469ee41b0d`。

业务侧单图入口位于 `gpu-worker/styleid_infer.py`。下一阶段先在 AutoDL 独立验证该适配器，再连接 Spring Boot Worker API。
