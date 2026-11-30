"""Run an installed PhotoRec on an authorized, readable disk image."""
import argparse, pathlib, shutil, subprocess, sys

def command(exe, source, output):
    source = pathlib.Path(source).resolve(strict=True)
    output = pathlib.Path(output).resolve()
    if not source.is_file():
        raise ValueError('Select a regular disk image, not a live device')
    if output.exists():
        raise ValueError('Output must be a new directory')
    return [str(exe), '/d', str(output / 'recup_dir'), str(source)]

def main():
    p = argparse.ArgumentParser(description=__doc__)
    p.add_argument('image'); p.add_argument('output'); p.add_argument('--photorec')
    a = p.parse_args()
    exe = a.photorec or shutil.which('photorec') or shutil.which('photorec_win.exe')
    if not exe: p.error('Install PhotoRec from cgsecurity.org or supply --photorec PATH')
    try:
        cmd = command(exe, a.image, a.output)
        print('Use a separate physical drive for output. Select the image and scan options in PhotoRec.', flush=True)
        pathlib.Path(a.output).resolve().mkdir(parents=True, exist_ok=False)
        return subprocess.call(cmd, cwd=str(pathlib.Path(a.output).resolve()))
    except (OSError, ValueError) as e:
        print(e, file=sys.stderr); return 1
if __name__ == '__main__': sys.exit(main())
