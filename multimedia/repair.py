#!/usr/bin/env python3
"""Desktop FFmpeg remux; source is never modified. Requires ffmpeg and ffprobe on PATH."""
import argparse, pathlib, subprocess, tempfile, os
p=argparse.ArgumentParser(description=__doc__);p.add_argument('source',type=pathlib.Path);p.add_argument('output',type=pathlib.Path);a=p.parse_args()
if not a.source.is_file() or a.output.exists() or a.source.resolve()==a.output.resolve(): p.error('Use a readable source and a new output path')
if a.output.suffix.lower() not in ('.mkv','.mp4','.m4a','.wav'): p.error('Output must be MKV, MP4, M4A or WAV')
fd,tmp=tempfile.mkstemp(suffix=a.output.suffix,dir=a.output.parent);os.close(fd)
try:
 subprocess.run(['ffmpeg','-nostdin','-v','warning','-y','-fflags','+discardcorrupt+genpts','-i',str(a.source.resolve()),'-map','0:v?','-map','0:a?','-c','copy',tmp],check=True)
 subprocess.run(['ffprobe','-v','error','-show_entries','stream=codec_name','-of','json',tmp],check=True)
 os.link(tmp,a.output);print('Remux candidate created; verify playback.')
finally: os.unlink(tmp)
