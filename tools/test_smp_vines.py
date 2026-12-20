"""Synthetic support chains. No world or client required."""
import unittest

from smp_verify_clearings import VINE_SUPPORTS, vine_contacts


class VineSupportTest(unittest.TestCase):
    def supports(self, faces, blocks, start=15):
        # One vine per section, spanning the Y=16 boundary.
        def chunk(cx, cz):
            return {(start + i) // 16: {"palette": [{"Properties": {face: "true"}}]}
                    for i, face in enumerate(faces)}

        def state(x, y, z):
            if x == z == 0 and start <= y < start + len(faces):
                return "minecraft:vine"
            return blocks.get((x, y, z), "minecraft:air")

        contacts = vine_contacts(state, chunk, 0, start, 0)
        return [block for _, _, block in contacts if block in VINE_SUPPORTS]

    def test_wall_below_full_support(self):
        blocks = {(0, 15, 1): "minecraft:mossy_cobblestone_wall"}
        self.assertFalse(self.supports(["south"], blocks))
        blocks[0, 16, 1] = "minecraft:mossy_cobblestone"
        self.assertEqual(self.supports(["south", "south"], blocks), [blocks[0, 16, 1]])

    def test_only_continuous_recorded_face_counts(self):
        blocks = {(-1, 16, 0): "minecraft:oak_leaves"}
        self.assertFalse(self.supports(["south", "west"], blocks))
        self.assertTrue(self.supports(["west", "west"], blocks))
        self.assertFalse(self.supports(["west"], blocks))
        self.assertFalse(self.supports(["west", "west"], {}))

    def test_ceiling_does_not_chain(self):
        self.assertFalse(self.supports(["up", "up"], {(0, 17, 0): "minecraft:stone"}))
        self.assertTrue(self.supports(["up"], {(0, 16, 0): "minecraft:stone"}))


if __name__ == "__main__":
    unittest.main()
