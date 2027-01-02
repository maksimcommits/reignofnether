"""List provenance clues without extracting or publishing assets."""
import csv
import hashlib
import subprocess
import sys
import zipfile
from pathlib import Path

root = Path(__file__).resolve().parents[1]
folder = root / 'src/main/resources'
paths = subprocess.check_output(['git', 'ls-files', 'src/main/resources'], cwd=root, text=True).splitlines()
first = {}
history = subprocess.check_output(
    ['git', 'log', '--reverse', '--format=@%H', '--diff-filter=A', '--no-renames',
     '--name-only', '--', 'src/main/resources'], cwd=root, text=True)
for line in history.splitlines():
    if line.startswith('@'):
        revision = line[1:]
    elif line:
        first.setdefault(line, revision)
with zipfile.ZipFile(sys.argv[1]) as vanilla:
    keys = set(vanilla.namelist())
    output = csv.writer(sys.stdout, lineterminator='\n')
    output.writerow(['path', 'sha256', 'first_add', 'same_path_in_client', 'signature'])
    for path in paths:
        f = root / path
        key = f.relative_to(folder).as_posix()
        data = f.read_bytes()
        match = 'absent'
        if key in keys:
            match = 'identical' if vanilla.read(key) == data else 'different'
        signature = ''
        if f.suffix == '.png' and not data.startswith(b'\x89PNG\r\n\x1a\n'):
            signature = 'WebP' if data[8:12] == b'WEBP' else 'unknown'
        output.writerow([key, hashlib.sha256(data).hexdigest(), first.get(path, ''), match, signature])
