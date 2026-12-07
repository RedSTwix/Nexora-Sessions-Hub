import pathlib
import tempfile
import unittest
from update_commercial_ad_hosts import APPROVED, refresh, select

def snapshot(hosts):
    return ("\n".join("||" + host + "^" for host in sorted(hosts)) + "\n").encode()

class UpdateTest(unittest.TestCase):
    def test_scope(self):
        data = snapshot(APPROVED) + b"||accounts.google.com^\n||new.example.org^\n"
        self.assertEqual(sorted(APPROVED), select(data))

    def test_invalid_upstream_keeps_old_file(self):
        with tempfile.TemporaryDirectory() as directory:
            dest = pathlib.Path(directory) / "hosts.txt"
            dest.write_text("old.example.org\n")
            with self.assertRaises(ValueError):
                refresh(b"invalid", dest)
            self.assertEqual("old.example.org\n", dest.read_text())

    def test_atomic_update_and_idempotence(self):
        with tempfile.TemporaryDirectory() as directory:
            dest = pathlib.Path(directory) / "hosts.txt"
            dest.write_text("old.example.org\n")
            data = snapshot(APPROVED)
            self.assertTrue(refresh(data, dest, check=True))
            self.assertEqual("old.example.org\n", dest.read_text())
            self.assertTrue(refresh(data, dest))
            updated = dest.read_bytes()
            self.assertFalse(refresh(data, dest))
            self.assertEqual(updated, dest.read_bytes())

if __name__ == "__main__":
    unittest.main()
