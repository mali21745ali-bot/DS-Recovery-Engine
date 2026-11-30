import unittest, tempfile
from pathlib import Path
from recover import command
class TestCommand(unittest.TestCase):
    def test_command(self):
        with tempfile.TemporaryDirectory() as d:
            p=Path(d); s=p/'image with spaces.img'; s.write_bytes(b'abc')
            self.assertEqual(command('photorec',s,p/'out'), ['photorec','/d',str(p/'out'/'recup_dir'),str(s)])
    def test_existing_output(self):
        with tempfile.TemporaryDirectory() as d:
            p=Path(d); s=p/'image.img'; s.touch()
            with self.assertRaises(ValueError): command('photorec',s,p)
    def test_directory_source(self):
        with tempfile.TemporaryDirectory() as d:
            with self.assertRaises(ValueError): command('photorec',d,Path(d)/'out')
if __name__=='__main__': unittest.main()
