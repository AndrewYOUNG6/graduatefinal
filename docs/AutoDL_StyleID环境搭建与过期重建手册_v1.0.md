# AutoDL StyleID 复现与过期重建手册 v1.0

> 修订日期：2026-12-01
>
> 只记录本项目已经跑通的主流程。目标是在 RTX 3090 上生成官方样例 `00_stylized_00.png`。

## 1. 固定版本

| 项目 | 已验证版本 |
|---|---|
| AutoDL 镜像 | Miniconda / Python 3.8 / Ubuntu 20.04 / CUDA 11.3 |
| GPU | RTX 3090 24GB |
| StyleID | `d4ea655dc1f7b19e0eac9553ad087132d18bb96f` |
| Python / PyTorch / torchvision | 3.8.5 / 1.11.0 / 0.12.0 |
| SD 1.4 SHA-256 | `fe4efff1e174c627256e44ec2991ba279b3816e364b49f9be2abc0b3ff3f8556` |
| CLIP 权重大小 | `1710671599` 字节 |
| CLIP SHA-256 | `f1a17cdbe0f36fec524f5cafb1c261ea3bbbc13e346e0f74fc9eb0460dedd0d3` |

## 2. 学术加速什么时候开关

开启：

```bash
source /etc/network_turbo
```

关闭：

```bash
unset http_proxy https_proxy HTTP_PROXY HTTPS_PROXY all_proxy ALL_PROXY
```

| 操作 | 状态 |
|---|---|
| 从 GitHub 克隆 StyleID、CLIP 等源码 | 开 |
| 从 Hugging Face 官方地址下载 SD 权重 | 开 |
| 使用 `hf-mirror.com` 下载 CLIP 模型 | 关 |
| Conda、pip 安装及离线推理 | 关 |

不要同时开启学术加速和 `hf-mirror.com`。

## 3. 无卡模式：准备代码和模型

### 3.1 建目录

加速：关。

```bash
mkdir -p /root/autodl-tmp/conda-envs /root/autodl-tmp/conda-pkgs
mkdir -p /root/autodl-tmp/stylelab/{models,smoke,outputs,logs,manifests,backups}
cd /root/autodl-tmp/stylelab
```

正确结果：`/root/autodl-tmp/stylelab` 下存在上述 6 个目录。

### 3.2 克隆 StyleID

加速：开。

```bash
source /etc/network_turbo
cd /root/autodl-tmp/stylelab
git -c http.version=HTTP/1.1 clone --depth 1 --single-branch \
  https://github.com/jiwoogit/StyleID.git
cd StyleID
git status
git rev-parse HEAD
```

正确结果：

```text
nothing to commit, working tree clean
d4ea655dc1f7b19e0eac9553ad087132d18bb96f
```

若中途失败并留下残缺目录，先把它改名为 `StyleID_incomplete`，再重新克隆。

### 3.3 下载 SD 1.4 权重

加速：开。

```bash
cd /root/autodl-tmp/stylelab/models
wget -c -O sd-v1-4.ckpt \
  https://huggingface.co/CompVis/stable-diffusion-v-1-4-original/resolve/main/sd-v1-4.ckpt
sha256sum sd-v1-4.ckpt
```

正确结果：哈希为：

```text
fe4efff1e174c627256e44ec2991ba279b3816e364b49f9be2abc0b3ff3f8556
```

### 3.4 下载 CLIP 模型

加速：先关闭，然后使用镜像站。

```bash
unset http_proxy https_proxy HTTP_PROXY HTTPS_PROXY all_proxy ALL_PROXY
CLIP_DIR=/root/autodl-tmp/stylelab/models/clip-vit-large-patch14
mkdir -p "$CLIP_DIR"
cd "$CLIP_DIR"

wget -O config.json https://hf-mirror.com/openai/clip-vit-large-patch14/resolve/main/config.json
wget -O merges.txt https://hf-mirror.com/openai/clip-vit-large-patch14/resolve/main/merges.txt
wget -O vocab.json https://hf-mirror.com/openai/clip-vit-large-patch14/resolve/main/vocab.json
wget -O tokenizer_config.json https://hf-mirror.com/openai/clip-vit-large-patch14/resolve/main/tokenizer_config.json
wget -O special_tokens_map.json https://hf-mirror.com/openai/clip-vit-large-patch14/resolve/main/special_tokens_map.json
wget -c -O pytorch_model.bin \
  https://hf-mirror.com/openai/clip-vit-large-patch14/resolve/main/pytorch_model.bin

stat -c '%s' pytorch_model.bin
sha256sum pytorch_model.bin
```

正确结果：

```text
1710671599
f1a17cdbe0f36fec524f5cafb1c261ea3bbbc13e346e0f74fc9eb0460dedd0d3
```

无卡模式内存很小，此时不要加载模型；大小和哈希正确即可。

## 4. GPU 模式：安装环境

切换 RTX 3090 有卡模式。以下安装过程关闭学术加速。

### 4.1 确认显卡

```bash
nvidia-smi
```

正确结果：显示 `NVIDIA GeForce RTX 3090`，显存约 `24576 MiB`。

### 4.2 创建 Conda 环境

```bash
unset http_proxy https_proxy HTTP_PROXY HTTPS_PROXY all_proxy ALL_PROXY
source /root/miniconda3/etc/profile.d/conda.sh
conda config --add envs_dirs /root/autodl-tmp/conda-envs
conda config --add pkgs_dirs /root/autodl-tmp/conda-pkgs

cd /root/autodl-tmp/stylelab/StyleID
conda env create -f environment.yaml 2>&1 | tee ../logs/conda-create.log
```

这一步曾在最后克隆 pip 的 GitHub 依赖时失败，但 Conda 环境已经创建成功。检查：

```bash
conda activate /root/autodl-tmp/conda-envs/StyleID
python --version
which python
python -c "import torch,torchvision; print(torch.__version__, torchvision.__version__)"
```

正确结果：

```text
Python 3.8.5
/root/autodl-tmp/conda-envs/StyleID/bin/python
1.11.0 0.12.0
```

### 4.3 补齐 GitHub 源码依赖

只有 `src/clip` 或 `src/taming-transformers` 缺失时才克隆。GitHub 下载时开启加速：

```bash
source /etc/network_turbo
cd /root/autodl-tmp/stylelab/StyleID
mkdir -p src

git -c http.version=HTTP/1.1 clone \
  https://github.com/openai/CLIP.git src/clip
git -C src/clip checkout d05afc436d78f1c48dc0dbf8e5980a9d471f35f6
```

本次 `taming-transformers` 已由上一步下载完成；若新实例中没有，再执行：

```bash
git -c http.version=HTTP/1.1 clone \
  https://github.com/CompVis/taming-transformers.git src/taming-transformers
git -C src/taming-transformers checkout 3ba01b241669f5ade541ce990f7650a3b8f65318
```

关闭加速并安装：

```bash
unset http_proxy https_proxy HTTP_PROXY HTTPS_PROXY all_proxy ALL_PROXY
python -m pip install -e src/taming-transformers -e src/clip
python -m pip check
python run_styleid.py --help
```

正确结果：出现 `No broken requirements found.`，且 `run_styleid.py --help` 能显示参数列表。

## 5. 链接模型并验证 GPU

加速：关。

```bash
cd /root/autodl-tmp/stylelab/StyleID
mkdir -p models/ldm/stable-diffusion-v1 openai
ln -sfn /root/autodl-tmp/stylelab/models/sd-v1-4.ckpt \
  models/ldm/stable-diffusion-v1/model.ckpt
ln -sfn /root/autodl-tmp/stylelab/models/clip-vit-large-patch14 \
  openai/clip-vit-large-patch14

export OMP_NUM_THREADS=8
export MKL_NUM_THREADS=8
export OPENBLAS_NUM_THREADS=8
export TRANSFORMERS_OFFLINE=1
export HF_HUB_OFFLINE=1

python -c "import torch; print(torch.version.cuda); print(torch.cuda.is_available()); print(torch.cuda.get_device_name(0))"
```

正确结果：

```text
11.3
True
NVIDIA GeForce RTX 3090
```

## 6. 跑官方单图样例

加速：关。

```bash
cd /root/autodl-tmp/stylelab/StyleID
mkdir -p /root/autodl-tmp/stylelab/smoke/official-00/{cnt,sty}
mkdir -p /root/autodl-tmp/stylelab/outputs/smoke-official-default

ln -sfn "$(realpath data/cnt/00.png)" \
  /root/autodl-tmp/stylelab/smoke/official-00/cnt/00.png
ln -sfn "$(realpath data/sty/00.png)" \
  /root/autodl-tmp/stylelab/smoke/official-00/sty/00.png

python -u run_styleid.py \
  --cnt /root/autodl-tmp/stylelab/smoke/official-00/cnt \
  --sty /root/autodl-tmp/stylelab/smoke/official-00/sty \
  --gamma 0.75 \
  --T 1.5 \
  --precomputed "" \
  --output_path /root/autodl-tmp/stylelab/outputs/smoke-official-default \
  2>&1 | tee /root/autodl-tmp/stylelab/logs/smoke-official-default.log

echo $?
find /root/autodl-tmp/stylelab/outputs/smoke-official-default -type f
```

正确结果：

```text
DDIM Inversion: 100%
DDIM Sampler: 100%
退出码 0
.../00_stylized_00.png
```

本次 RTX 3090 实测总耗时约 11 秒。

## 7. 保存复现证据

```bash
cd /root/autodl-tmp/stylelab
conda env export --no-builds > manifests/styleid-environment-export.yml
/root/autodl-tmp/conda-envs/StyleID/bin/python -m pip freeze \
  > manifests/styleid-pip-freeze.txt
tar -czf backups/styleid-reproduction-$(date +%Y%m%d).tar.gz \
  outputs logs manifests
sha256sum backups/styleid-reproduction-$(date +%Y%m%d).tar.gz \
  > backups/styleid-reproduction-$(date +%Y%m%d).tar.gz.sha256
ls -lh backups/styleid-reproduction-$(date +%Y%m%d)*
```

正确结果：能看到 `.tar.gz` 和 `.tar.gz.sha256` 两个文件。下载到本地后即可关机。

## 8. 我们实际遇到的两个安装问题

### 环境半成品：`prefix already exists`

只删除半成品环境，保留已经下载的包缓存：

```bash
rm -rf -- /root/autodl-tmp/conda-envs/StyleID
```

### torchvision 缓存损坏

只删除损坏的 torchvision，保留 1GB 的 PyTorch 缓存：

```bash
find /root/autodl-tmp/conda-pkgs -maxdepth 1 \
  -name 'torchvision-0.12.0-py38_cu113*' -exec rm -rf -- {} +
rm -rf -- /root/autodl-tmp/conda-envs/StyleID
```

然后重新执行第 4.2 节。

## 9. 完成标准

- StyleID、SD、CLIP 的提交号或哈希正确。
- PyTorch 1.11.0 能识别 RTX 3090。
- 官方 `00.png + 00.png` 推理退出码为 0。
- `00_stylized_00.png` 能正常打开。
- 日志、环境清单和结果压缩包已下载。

满足以上 5 项，StyleID 官方复现即完成。Worker、Spring Boot 和小程序联调另写联调手册，不混在本文中。
