import unittest

from worker import WorkerTaskError, inference_parameters, template_reference_image


class WorkerParameterTest(unittest.TestCase):
    def test_reads_complete_snapshot(self):
        job = {
            "strength": "medium",
            "paramSnapshot": {
                "contractVersion": "1.0",
                "strength": "medium",
                "modelVersion": "StyleID-d4ea655-sd-v1-4",
                "parameters": {"gamma": 0.75, "temperature": 1.5, "ddimInvSteps": 50},
            },
        }

        self.assertEqual((0.75, 1.5, 50), inference_parameters(job))

    def test_accepts_json_snapshot(self):
        job = {
            "strength": "strong",
            "paramSnapshot": '{"contractVersion":"1.0","modelVersion":"StyleID-d4ea655-sd-v1-4","strength":"strong","parameters":{"gamma":0.3,"temperature":1.5,"ddimInvSteps":50}}',
        }

        self.assertEqual((0.3, 1.5, 50), inference_parameters(job))

    def test_rejects_incomplete_snapshot(self):
        job = {"strength": "medium", "paramSnapshot": {"contractVersion": "1.0", "modelVersion": "StyleID-d4ea655-sd-v1-4", "strength": "medium", "parameters": {}}}

        with self.assertRaises(WorkerTaskError) as raised:
            inference_parameters(job)

        self.assertEqual("INVALID_PARAM_SNAPSHOT", raised.exception.code)

    def test_rejects_unsupported_contract(self):
        job = {
            "strength": "medium",
            "paramSnapshot": {
                "contractVersion": "2.0",
                "modelVersion": "StyleID-d4ea655-sd-v1-4",
                "strength": "medium",
                "parameters": {"gamma": 0.75, "temperature": 1.5, "ddimInvSteps": 50},
            },
        }

        with self.assertRaises(WorkerTaskError) as raised:
            inference_parameters(job)

        self.assertEqual("UNSUPPORTED_PARAM_CONTRACT", raised.exception.code)

    def test_reads_template_reference_from_snapshot(self):
        job = {
            "paramSnapshot": {
                "templateReferenceImageId": "image-template-ref-1",
            }
        }
        self.assertEqual("image-template-ref-1", template_reference_image(job))


if __name__ == "__main__":
    unittest.main()
