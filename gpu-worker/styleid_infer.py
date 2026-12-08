#!/usr/bin/env python3
"""Single-pair adapter for the official StyleID repository.

The official entry point accepts directories and writes a generated filename.
This adapter gives the business worker a stable file-in/file-out contract.
"""

import argparse
import os
import pathlib
import shutil
import subprocess
import sys
import tempfile


STRENGTH_PARAMETERS = {
    "weak": (0.85, 1.5),
    "medium": (0.75, 1.5),
    "strong": (0.30, 1.5),
}


def _positive_float(value, name):
    number = float(value)
    if number <= 0:
        raise ValueError(f"{name} must be greater than zero")
    return number


def _positive_int(value, name):
    number = int(value)
    if number <= 0:
        raise ValueError(f"{name} must be greater than zero")
    return number


def resolve_parameters(strength, gamma=None, temperature=None):
    if strength not in STRENGTH_PARAMETERS:
        raise ValueError(f"unsupported strength: {strength}")
    default_gamma, default_temperature = STRENGTH_PARAMETERS[strength]
    resolved_gamma = default_gamma if gamma is None else float(gamma)
    if not 0 < resolved_gamma <= 1:
        raise ValueError("gamma must be in (0, 1]")
    resolved_temperature = default_temperature if temperature is None else _positive_float(temperature, "temperature")
    return resolved_gamma, resolved_temperature


def run_inference(
    styleid_root,
    content,
    style,
    output,
    strength="medium",
    gamma=None,
    temperature=None,
    ddim_inv_steps=50,
    python_executable=sys.executable,
    work_root=None,
    threads=8,
):
    styleid_root = pathlib.Path(styleid_root).expanduser().resolve()
    content = pathlib.Path(content).expanduser().resolve()
    style = pathlib.Path(style).expanduser().resolve()
    output = pathlib.Path(output).expanduser().resolve()
    runner = styleid_root / "run_styleid.py"

    if not runner.is_file():
        raise FileNotFoundError(f"StyleID entry point not found: {runner}")
    if not content.is_file():
        raise FileNotFoundError(f"content image not found: {content}")
    if not style.is_file():
        raise FileNotFoundError(f"style image not found: {style}")

    gamma, temperature = resolve_parameters(strength, gamma, temperature)
    ddim_inv_steps = _positive_int(ddim_inv_steps, "ddim_inv_steps")
    work_parent = pathlib.Path(work_root).expanduser().resolve() if work_root else None
    if work_parent:
        work_parent.mkdir(parents=True, exist_ok=True)

    with tempfile.TemporaryDirectory(prefix="stylelab-styleid-", dir=str(work_parent) if work_parent else None) as temp_dir:
        temp = pathlib.Path(temp_dir)
        content_dir, style_dir, result_dir = temp / "content", temp / "style", temp / "result"
        content_dir.mkdir()
        style_dir.mkdir()
        result_dir.mkdir()
        shutil.copy2(content, content_dir / f"content{content.suffix.lower() or '.png'}")
        shutil.copy2(style, style_dir / f"style{style.suffix.lower() or '.png'}")

        command = [
            str(python_executable),
            "-u",
            str(runner),
            "--cnt",
            str(content_dir),
            "--sty",
            str(style_dir),
            "--gamma",
            str(gamma),
            "--T",
            str(temperature),
            "--ddim_inv_steps",
            str(ddim_inv_steps),
            "--precomputed",
            "",
            "--output_path",
            str(result_dir),
        ]
        environment = os.environ.copy()
        thread_count = str(max(1, int(threads)))
        environment.update(
            {
                "OMP_NUM_THREADS": thread_count,
                "MKL_NUM_THREADS": thread_count,
                "OPENBLAS_NUM_THREADS": thread_count,
                "TRANSFORMERS_OFFLINE": "1",
                "HF_HUB_OFFLINE": "1",
            }
        )
        print(
            f"StyleID inference started: strength={strength}, gamma={gamma}, T={temperature}, ddim_inv_steps={ddim_inv_steps}",
            flush=True,
        )
        subprocess.run(command, cwd=styleid_root, env=environment, check=True)

        candidates = sorted(result_dir.rglob("*.png"))
        if len(candidates) != 1:
            names = ", ".join(str(path.relative_to(result_dir)) for path in candidates)
            raise RuntimeError(f"expected one StyleID result, found {len(candidates)}: {names}")
        output.parent.mkdir(parents=True, exist_ok=True)
        temporary_output = output.with_name(output.name + ".tmp")
        shutil.copy2(candidates[0], temporary_output)
        os.replace(temporary_output, output)
        print(f"StyleID result saved: {output}", flush=True)
        return output


def build_parser():
    parser = argparse.ArgumentParser(description="Run official StyleID for one content/style pair")
    parser.add_argument("--styleid-root", default=os.environ.get("STYLEID_ROOT", "/root/autodl-tmp/stylelab/StyleID"))
    parser.add_argument("--content", required=True)
    parser.add_argument("--style", required=True)
    parser.add_argument("--output", required=True)
    parser.add_argument("--strength", choices=sorted(STRENGTH_PARAMETERS), default="medium")
    parser.add_argument("--gamma", type=float)
    parser.add_argument("--temperature", "--T", dest="temperature", type=float)
    parser.add_argument("--ddim-inv-steps", dest="ddim_inv_steps", type=int, default=50)
    parser.add_argument("--python", default=os.environ.get("STYLEID_PYTHON", sys.executable))
    parser.add_argument("--work-root", default=os.environ.get("STYLEID_WORK_ROOT"))
    parser.add_argument("--threads", type=int, default=int(os.environ.get("STYLEID_CPU_THREADS", "8")))
    return parser


def main():
    args = build_parser().parse_args()
    run_inference(
        styleid_root=args.styleid_root,
        content=args.content,
        style=args.style,
        output=args.output,
        strength=args.strength,
        gamma=args.gamma,
        temperature=args.temperature,
        ddim_inv_steps=args.ddim_inv_steps,
        python_executable=args.python,
        work_root=args.work_root,
        threads=args.threads,
    )


if __name__ == "__main__":
    main()
