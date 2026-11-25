# Makes the all-in-one jar: the Giants Guide mod (jj_giants, built in guide/) with every giant mod nested inside it
# (Fabric jar-in-jar). Each giant keeps its own id inside, so old worlds keep working.
# usage: python3 make_bundle.py <bundle-version> <out-dir> [--guide <guide jar>] [--giants <folder>] [giant jar ...]
#   default guide jar: the newest guide/build/libs/jj_giants-<ver>.jar; default giants: the newest jar in each
#   repo's release/, the repos side by side in the folder this repo is in (--giants: another folder holding them).
#   The Hollowbell's own jar comes from this repo's release/.
import zipfile, json, glob, re, sys, os
# the guide's key, its repo's folder, and its mod id
REPOS = [('pitchgut', 'pitchgut', 'mountain_breathes'), ('furrowmaw', 'furrowmaw', 'furrowmaw'),
         ('cerberus', 'cerberus', 'fire_ice_cerberus'), ('hollowbell', None, 'hollowbell'),
         ('lanternwillow', 'lanternwillow', 'lanternwillow'), ('wreckback', 'wreckback', 'wreckback'),
         ('swarmforge', 'swarmforge', 'swarmforge'), ('gloamwick', 'gloamwick', 'gloamwick'),
         ('hearthstride', 'hearthstride', 'hearthstride'), ('tickmoor', 'tickmoor-mod', 'tickmoor'),
         ('grinmask', 'grinmask', 'grinmask')]
WORDS = {9: 'nine', 10: 'ten', 11: 'eleven', 12: 'twelve', 13: 'thirteen'}
HERE = os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
def ver(p):
    m = re.search(r'-(\d+(?:\.\d+)*)\.jar$', p)
    return tuple(int(x) for x in m.group(1).split('.')) if m else ()
def take(flag, rest):
    if flag not in rest: return None
    i = rest.index(flag); v = rest[i + 1]; del rest[i:i + 2]; return v
args = sys.argv[1:]
if len(args) < 2: raise SystemExit('usage: make_bundle.py <bundle-version> <out-dir> [--guide jar] [--giants folder] [jars]')
bver, out = args[0], args[1]
rest = args[2:]
guide = take('--guide', rest)
giants = take('--giants', rest) or os.path.dirname(HERE)
if guide is None:
    found = [p for p in glob.glob(os.path.join(HERE, 'guide/build/libs/jj_giants-*.jar')) if ver(p)]
    if not found: raise SystemExit('no guide jar in guide/build/libs: build the guide first, or pass --guide')
    guide = max(found, key=ver)
def newest(folder):
    rel = os.path.join(HERE if folder is None else os.path.join(giants, folder), 'release')
    # (a giant's release folder can hold an older all-in-one jar too: only take that giant's own jars)
    js = [p for p in glob.glob(os.path.join(rel, '*.jar')) if ver(p) and not os.path.basename(p).startswith('giants-all-')]
    if not js: raise SystemExit(f'no released jar in {rel}: pass the jars by hand')
    return max(js, key=ver)
jars = rest or [newest(folder) for _, folder, _ in REPOS]
ids = []
for p in jars:
    with zipfile.ZipFile(p) as z:
        fmj = json.loads(z.read('fabric.mod.json'))
    ids.append((fmj['id'], fmj['version'], fmj.get('name', fmj['id'])))
# every giant exactly once, nothing else
want = sorted(m for _, _, m in REPOS)
got = sorted(i for i, _, _ in ids)
missing = sorted(set(want) - set(got))
twice = sorted({i for i in got if got.count(i) > 1})
other = sorted(set(got) - set(want))
if missing or twice or other:
    raise SystemExit(f'the nested mods are wrong: missing {missing}, twice {twice}, not a giant {other}')
n = len(ids)
count = WORDS.get(n, str(n))
with zipfile.ZipFile(guide) as gz:
    fmj = json.loads(gz.read('fabric.mod.json'))
    if fmj.get('id') != 'jj_giants': raise SystemExit(f'{guide} is not the Giants Guide')
    fmj['version'] = bver
    fmj['name'] = f'Giants Guide (all {count})'
    fmj['description'] = (f'All {count} giants in one jar, and the Giants Guide: '
                          + ', '.join(f'{nm} {v}' for _, v, nm in ids) + '.')
    fmj.get('entrypoints', {}).pop('fabric-gametest', None)  # the guide's own tests stay out of the jar people play with
    fmj['jars'] = [{'file': 'META-INF/jars/' + os.path.basename(p)} for p in jars]
    os.makedirs(out, exist_ok=True)
    dst = os.path.join(out, f'giants-all-{bver}.jar')
    with zipfile.ZipFile(dst, 'w', zipfile.ZIP_DEFLATED) as z:
        z.writestr('fabric.mod.json', json.dumps(fmj, indent=2))
        for it in gz.infolist():
            if it.filename == 'fabric.mod.json' or it.filename.startswith('net/jj/giants/test/'): continue
            z.writestr(it, gz.read(it.filename))
        for p in jars:  # nested jars are already compressed: store them as they are
            z.write(p, 'META-INF/jars/' + os.path.basename(p), compress_type=zipfile.ZIP_STORED)
print(dst, os.path.getsize(dst))
print('  guide', os.path.basename(guide))
for i in ids: print(' ', *i)
