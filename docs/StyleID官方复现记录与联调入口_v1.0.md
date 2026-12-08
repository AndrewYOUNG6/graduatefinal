# StyleID 官方复现记录与联调入口 v1.0

日期：2026-11-25

## 1. 结论

StyleID 官方主链路已在 AutoDL RTX 3090 上完成复现。默认平衡参数与高风格保真参数均成功生成 512×512 风格化结果，单次纯推理约 11 秒。项目已具备从“论文复现”进入“单图推理封装与系统联调”的条件。

## 2. 固定环境

| 项目 | 结果 |
|---|---|
| 官方仓库 | `https://github.com/jiwoogit/StyleID` |
| 提交号 | `d4ea655dc1f7b19e0eac9553ad087132d18bb96f` |
| GPU | RTX 3090 24GB |
| Python | 3.8.5 |
| PyTorch | 1.11.0 |
| torchvision | 0.12.0 |
| CUDA Runtime | 11.3 |
| SD 权重 | `sd-v1-4.ckpt`，官方 SHA-256 校验通过 |
| CLIP | `openai/clip-vit-large-patch14`，LFS 大小与 SHA-256 校验通过 |

完整 Conda 导出、pip freeze、日志和结果图位于：

```text
D:\work\graduate\code\autodl_enviroment\styleid-reproduction-20261125.tar.gz
```

证据包 SHA-256：`0b1521b940340da928980266b4142b560e8b18eb368f58bc68d99b469ee41b0d`

## 3. 实验结果

输入采用官方样例 `data/cnt/00.png + data/sty/00.png`，执行 50 步 DDIM inversion 与 50 步 DDIM sampling，并关闭数 GB 级中间特征缓存。

| 组别 | gamma | T | 反演耗时 | 总推理耗时 | 结果 |
|---|---:|---:|---:|---:|---|
| 默认平衡 | 0.75 | 1.5 | 8.0262 秒 | 11.0567 秒 | 成功 |
| 高风格保真 | 0.30 | 1.5 | 8.0191 秒 | 11.0003 秒 | 成功 |

这里的总推理耗时来自官方脚本内部计时，不包含冷启动时模型权重加载时间。系统联调时还要分别记录冷启动总耗时与热运行耗时。

## 4. 已完成的工程入口

新增 `gpu-worker/styleid_infer.py`，将官方“目录输入、自动命名输出”封装为：

```text
一张内容图 + 一张风格图 + 强度参数 -> 指定路径的一张 PNG 结果图
```

适配器负责创建任务独立临时目录、安全调用官方脚本、设置合法线程数、强制离线读取 CLIP、关闭 `precomputed_feats`、检查唯一结果并原子写入目标文件。

`gpu-worker/worker.py` 已改为调用适配器。自定义模式使用用户上传的参考风格图；模板模式暂时从 AutoDL 的 `template-styles/<templateId>.*` 读取固定参考图。

## 5. 当前未闭环项

1. AutoDL 尚未部署本次新增的 `gpu-worker` 文件。
2. Spring Boot 当前主要运行在本地电脑，AutoDL 无法访问本机 `127.0.0.1:8080`。
3. 四个模板尚未准备对应的固定参考风格图片。
4. `weak` 强度的 `gamma=0.85` 是暂定值，尚未完成实验标定。
5. 当前每个任务都会冷启动并加载模型；完整联调成功后应改成长驻模型服务。

## 6. 下一步顺序

1. 上传 `gpu-worker/styleid_infer.py` 到 AutoDL，以官方 `00+00` 样例做适配器冒烟测试。
2. 第一轮真实联调只开放自定义风格模式，或为四个模板准备来源清晰的参考风格图。
3. 给 Spring Boot 提供 AutoDL 可访问的 HTTPS 地址并统一 Worker Token。
4. 跑通“小程序上传 → TiDB任务 → AutoDL领取 → StyleID推理 → 后端保存 → 小程序查看”。
5. 闭环稳定后实现模型常驻、任务心跳和失败重试增强。
