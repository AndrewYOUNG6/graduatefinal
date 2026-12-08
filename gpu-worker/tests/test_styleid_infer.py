import pathlib
import tempfile
import textwrap
import unittest

from styleid_infer import resolve_parameters, run_inference


class StyleIdInferTest(unittest.TestCase):
    def test_official_strength_mapping(self):
        self.assertEqual((0.75, 1.5), resolve_parameters("medium"))
        self.assertEqual((0.30, 1.5), resolve_parameters("strong"))

    def test_single_pair_contract(self):
        with tempfile.TemporaryDirectory() as directory:
            root = pathlib.Path(directory)
            styleid_root = root / "StyleID"
            styleid_root.mkdir()
            runner = styleid_root / "run_styleid.py"
            runner.write_text(
                textwrap.dedent(
                    """
                    import argparse
                    import pathlib
                    parser = argparse.ArgumentParser()
                    parser.add_argument('--cnt')
                    parser.add_argument('--sty')
                    parser.add_argument('--gamma')
                    parser.add_argument('--T')
                    parser.add_argument('--ddim_inv_steps')
                    parser.add_argument('--precomputed')
                    parser.add_argument('--output_path')
                    args = parser.parse_args()
                    output = pathlib.Path(args.output_path)
                    output.mkdir(parents=True, exist_ok=True)
                    (output / 'content_stylized_style.png').write_bytes((args.gamma + ',' + args.T + ',' + args.ddim_inv_steps).encode())
                    """
                ),
                encoding="utf-8",
            )
            content, style, output = root / "content.png", root / "style.png", root / "result.png"
            content.write_bytes(b"content")
            style.write_bytes(b"style")

            run_inference(styleid_root, content, style, output, strength="strong", ddim_inv_steps=30, threads=2)

            self.assertTrue(output.is_file())
            self.assertEqual(b"0.3,1.5,30", output.read_bytes())


if __name__ == "__main__":
    unittest.main()
