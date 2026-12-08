#!/usr/bin/env bash
set -euo pipefail

STYLELAB_ROOT="${STYLELAB_ROOT:-/root/autodl-tmp/stylelab}"
WORKER_ROOT="${WORKER_ROOT:-${STYLELAB_ROOT}/gpu-worker}"

source /root/miniconda3/etc/profile.d/conda.sh
conda activate "${STYLELAB_ROOT}/conda-envs/StyleID"

python -u "${WORKER_ROOT}/styleid_infer.py" \
  --styleid-root "${STYLELAB_ROOT}/StyleID" \
  --content "${STYLELAB_ROOT}/StyleID/data/cnt/00.png" \
  --style "${STYLELAB_ROOT}/StyleID/data/sty/00.png" \
  --strength medium \
  --output "${STYLELAB_ROOT}/outputs/adapter-smoke.png" \
  --work-root "${STYLELAB_ROOT}/worker-tmp"

test -s "${STYLELAB_ROOT}/outputs/adapter-smoke.png"
sha256sum "${STYLELAB_ROOT}/outputs/adapter-smoke.png"
echo "StyleLab adapter smoke test: OK"
