"""Export only numeric RONQA samples. One input per independent network run."""
import csv
from pathlib import Path
import sys


def samples(path):
    rows = {}
    for line in path.read_text(errors='replace').splitlines():
        if line.startswith('RONQA SAMPLE '):
            values = dict(p.split('=') for p in line.split()[2:])
            key = int(values['n']), int(values['ticks'])
            if key in rows or values['astar'] != 'true' or int(values['live']) != key[0]:
                raise ValueError(f'Invalid sample {key}')
            rows[key] = values
    if set(rows) != {(n, t) for n in (50, 100, 200, 500) for t in (100, 200)}:
        raise ValueError('Missing or unexpected load stage')
    for count in (50, 100, 200, 500):
        first, last = rows[count, 100], rows[count, 200]
        seconds = float(last['seconds'])
        mspt = (float(first['mspt100']) + float(last['mspt100'])) / 2
        yield [count, seconds, round(200 / seconds, 2), round(mspt, 3),
               float(first['mspt100']), float(last['mspt100']),
               float(first['p95ms100']), float(last['p95ms100']),
               int(last['peakMiB']), float(last['queueAvg']), int(last['queueMax']),
               float(last['movingAvg']), int(last['bytes']), int(last['packets']),
               round(int(last['bytes']) / seconds / 1024, 1),
               round(int(last['packets']) / seconds, 1)]


if __name__ == '__main__':
    if len(sys.argv) < 2:
        sys.exit('Usage: metrics.py network-Server.log [...]')
    writer = csv.writer(sys.stdout, lineterminator='\n')
    writer.writerow('run units seconds tps mspt mspt_first mspt_last p95_first p95_last peak_heap_mib '
                    'queue_mean queue_max moving_mean outbound_bytes mod_packets kib_s mod_packets_s'.split())
    for i, name in enumerate(sys.argv[1:], 1):
        for row in samples(Path(name)):
            writer.writerow([i, *row])
