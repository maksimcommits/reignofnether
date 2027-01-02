"""Private, disposable Forge dev worlds. Never reads or writes production saves."""
import argparse
import json
import os
from pathlib import Path
import subprocess
import tempfile
import time

ROOT = Path(__file__).resolve().parents[1]
OUT = ROOT / 'build' / 'qa'
JAVA = Path(os.environ['JAVA_HOME']) / 'bin'


def spec(side):
    return json.loads((OUT / f'run{side}.json').read_text())


def compile_probes():
    dest = OUT / 'classes'
    dest.mkdir(exist_ok=True)
    subprocess.run([JAVA / 'javac', '-proc:none', '-cp',
                    str(ROOT / 'build/classes/java/main') + os.pathsep + spec('Client')['compile'],
                    '-d', dest, *sorted((ROOT / 'qa').glob('*.java'))], check=True)


def launch(side, directory, mode):
    profile = spec(side)
    env = dict(os.environ, MOD_CLASSES=profile['mods'] + os.pathsep + 'reignofnether%%' + str(OUT / 'classes'))
    cmd = [JAVA / 'java', '-Xmx2100m', '-XX:ActiveProcessorCount=2', '-Dron.qa=' + mode,
           '-Dron.menu=' + str(mode == 'menu').lower(), *profile['args']]
    if side == 'Client':
        env.update(LIBGL_ALWAYS_SOFTWARE='1', LP_NUM_THREADS='1', ALSOFT_DRIVERS='null')
        cmd = ['xvfb-run', '-a', '-s', '-screen 0 1280x720x24', *cmd,
               '--username', 'StageOne', '--width', '854', '--height', '480']
        if mode == 'network':
            cmd += ['--quickPlayMultiplayer', '127.0.0.1:25578']
        (directory / 'options.txt').write_text('renderDistance:5\nmaxFps:20\ngraphicsMode:0\nskipMultiplayerWarning:true\n')
    else:
        cmd += ['nogui']
    log = directory.parent / f'{mode}-{side}.log'
    with log.open('w') as stream:
        return subprocess.Popen(cmd, cwd=directory, env=env, stdout=stream, stderr=subprocess.STDOUT,
                                start_new_session=True)


def prepare(base, consent):
    client = base / 'client'
    server = base / 'server'
    client.mkdir()
    server.mkdir()
    if consent:
        (server / 'eula.txt').write_text('eula=true\n')
    layers = [{'block': 'minecraft:bedrock', 'height': 1}, {'block': 'minecraft:dirt', 'height': 2},
              {'block': 'minecraft:grass_block', 'height': 1}]
    generator = json.dumps(dict(layers=layers, biome='minecraft:plains', structure_overrides=[]))
    (server / 'server.properties').write_text(
        'server-ip=127.0.0.1\nserver-port=25578\nlevel-name=probe\nlevel-type=minecraft:flat\n'
        'level-seed=179\nview-distance=5\nsimulation-distance=5\nenable-rcon=false\n'
        'online-mode=false\nenforce-secure-profile=false\nmax-players=1\ngenerator-settings=' + generator + '\n')
    return server, client


def stop(process):
    import signal
    if process.poll() is None:
        os.killpg(process.pid, signal.SIGTERM)
        try:
            process.wait(15)
        except subprocess.TimeoutExpired:
            os.killpg(process.pid, signal.SIGKILL)
            process.wait()


def markers(path):
    return [s for s in path.read_text(errors='replace').splitlines() if s.startswith('RONQA ')]


def require(condition, detail):
    if not condition:
        raise RuntimeError(detail)


def check(base, mode):
    side = 'Client' if mode == 'menu' else 'Server'
    lines = markers(base / f'{mode}-{side}.log')
    for line in lines:
        print(line)
    if mode == 'menu':
        require('RONQA MENU' in lines, 'TitleScreen not reached')
    elif mode == 'network':
        client = markers(base / 'network-Client.log')
        require('RONQA COMMAND' in client and 'RONQA MOVE verified=true' in lines, 'client MOVE failed')
        require('RONQA END' in lines, 'incomplete run')
        for n in (50, 100, 200, 500):
            samples = [dict(p.split('=') for p in line.split()[2:]) for line in lines
                       if line.startswith(f'RONQA SAMPLE n={n} ')]
            require([s['ticks'] for s in samples] == ['100', '200'], f'missing samples for {n}')
            require(all(int(s['live']) == n and float(s['movingAvg']) > 0 and
                        int(s['packets']) > 0 and int(s['bytes']) > 0 and s['astar'] == 'true'
                        for s in samples), f'inactive army or missing traffic for {n}')
            require(f'RONQA CLIENT owned={n} research=true' in client, f'client did not see {n} units')
    elif mode == 'systems':
        require(any(s.startswith('RONQA QUEUE start=true duplicate=false ') for s in lines), 'production queue')
        require('RONQA PAID complete=true wood=375' in lines, 'research cost or completion')
        require('RONQA CONVERT owner=true' in lines, 'conversion')
        require(any(s.startswith('RONQA COMBAT hp=0.0 ') and s.endswith('research=true') for s in lines),
                'combat or research')
        for i in range(3):
            rows = [s for s in lines if f' team={i} ' in s]
            require(any('woodGone=true' in s and 'cargo=0 ' not in s for s in rows), f'gather team {i}')
            require(rows and 'built=true' in rows[-1] and 'cargo=0 wood=515 ' in rows[-1], f'base or deposit team {i}')
    elif mode == 'reload':
        require('RONQA PAID restored=true wood=375' in lines, 'paid research after restart')
        require('RONQA STOCK 515 515 515' in lines, 'stock after reload')
        require('RONQA RELOAD bases=3 research=true workers=3' in lines, 'restored state')


def run(base, server, client, mode):
    is_client = mode == 'menu'
    proc = launch('Client' if is_client else 'Server', client if is_client else server, mode)
    peer = None
    try:
        if mode == 'network':
            for _ in range(150):
                if 'Done (' in (base / 'network-Server.log').read_text(errors='replace'):
                    break
                require(proc.poll() is None, 'server exited during startup')
                time.sleep(1)
            else:
                raise TimeoutError('server not ready')
            peer = launch('Client', client, mode)
        require(proc.wait(timeout=420) == 0, f'{mode} process failed')
        check(base, mode)
    finally:
        if peer is not None:
            stop(peer)
        stop(proc)


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument('mode', choices=['systems', 'network', 'menu', 'all'])
    parser.add_argument('--accept-eula', action='store_true',
                        help='I accept https://www.minecraft.net/eula for this local server')
    args = parser.parse_args()
    if args.mode != 'menu' and not args.accept_eula:
        parser.error('server tests require explicit --accept-eula from the owner')
    compile_probes()
    modes = ['menu', 'systems', 'network'] if args.mode == 'all' else [args.mode]
    for mode in modes:
        base = Path(tempfile.mkdtemp(prefix=mode + '-', dir=OUT))
        print('Local logs:', base, flush=True)
        server, client = prepare(base, args.accept_eula and mode != 'menu')
        run(base, server, client, mode)
        if mode == 'systems':
            run(base, server, client, 'reload')


if __name__ == '__main__':
    main()
