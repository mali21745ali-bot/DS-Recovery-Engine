# DS Recovery V0.9 — desktop PhotoRec companion
Add these files to the V0.8 repository. No Android source or workflow changes.
Install Python 3 and obtain PhotoRec from https://www.cgsecurity.org/wiki/TestDisk_Download .
On Windows, run in a terminal from the repository:

    python photorec/recover.py D:\images\card.img E:\recovered-v09 --photorec C:\testdisk\photorec_win.exe

On Linux with PhotoRec on PATH:

    python3 photorec/recover.py /path/card.img /other-drive/recovered-v09

Use only your own or authorized disk images. Output must be a new directory on a separate physical drive. The wrapper cannot verify physical drive separation. PhotoRec opens interactively; choose the appropriate partition, filesystem and scan scope. Do not write recovered files to the source medium. Results are candidates, not proof of deletion. No image acquisition, encryption bypass, Android native binary, or PhotoRec redistribution is included. PhotoRec itself must be installed separately; consult its GPL licensing terms before distributing a bundled version. Android APK remains V0.8. Tests validate command construction and input checks, not actual PhotoRec recovery.
