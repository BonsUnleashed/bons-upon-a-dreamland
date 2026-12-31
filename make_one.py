"""Put the Dreamland port's jar into our part's jar (Forge's Jar-in-Jar). Python 3, standard library only.

  python make_one.py --outer <our part> --nested <the port> --out <the one file>

The result is the outer jar, entry for entry and byte for byte, plus two entries: META-INF/jarjar/<the port's jar, unchanged> and
META-INF/jarjar/metadata.json, the list Forge reads at start. Both mods keep their ids and settings files. The same two jars
always give the same bytes.
"""
import hashlib
import io
import json
import re
import sys
import zipfile
from pathlib import Path

HERE = Path(__file__).resolve().parent
ROOT = HERE.parent
OUTER = ROOT / 'kit/expansion/dreamland_expansion-1.20.1-2.3.0.jar'
NESTED = ROOT / 'kit/port/Dreamland-forge-1.20.1-1.3.2.jar'
GROUP, ARTIFACT = 'com.github.dragoni7', 'dreamland'        # the port's own package and mod id


def arg(name, default):
    return Path(sys.argv[sys.argv.index(name) + 1]) if name in sys.argv else default


def sha(data):
    return hashlib.sha256(data).hexdigest()


def toml_version(jar_bytes, mod_id):
    with zipfile.ZipFile(io.BytesIO(jar_bytes)) as z:
        text = z.read('META-INF/mods.toml').decode('utf-8')
    block = text[text.index('modId="%s"' % mod_id):]
    return re.search(r'(?m)^\s*version\s*=\s*"([^"]+)"', block).group(1)


def build(outer_bytes, nested_bytes, nested_name):
    version = toml_version(nested_bytes, ARTIFACT)
    path = 'META-INF/jarjar/' + nested_name
    meta = {'jars': [{'identifier': {'group': GROUP, 'artifact': ARTIFACT},
                      'version': {'range': '[%s,)' % version, 'artifactVersion': version},
                      'path': path, 'isObfuscated': False}]}
    buf = io.BytesIO()
    with zipfile.ZipFile(io.BytesIO(outer_bytes)) as zin, zipfile.ZipFile(buf, 'w') as zout:
        names = zin.namelist()
        assert not [n for n in names if n.startswith('META-INF/jarjar/')], 'the outer jar already carries jars'
        ref = zin.getinfo('META-INF/mods.toml')
        for info in zin.infolist():
            zout.writestr(info, b'' if info.is_dir() else zin.read(info.filename))
        for name, data in ((path, nested_bytes), ('META-INF/jarjar/metadata.json', (json.dumps(meta, indent=2) + '\n').encode('utf-8'))):
            zi = zipfile.ZipInfo(name, ref.date_time)
            zi.compress_type, zi.external_attr, zi.create_system = zipfile.ZIP_DEFLATED, ref.external_attr, ref.create_system
            zout.writestr(zi, data)
    return buf.getvalue(), meta, path


def main():
    outer, nested = arg('--outer', OUTER), arg('--nested', NESTED)
    out = arg('--out', HERE / 'out' / ('%s-with-%s' % (outer.stem, nested.stem.replace('-forge-1.20.1', '').lower()) + '.jar'))
    ob, nb = outer.read_bytes(), nested.read_bytes()
    data, meta, path = build(ob, nb, nested.name)
    again = build(ob, nb, nested.name)[0]
    assert data == again, 'two builds differ'
    with zipfile.ZipFile(io.BytesIO(data)) as z, zipfile.ZipFile(io.BytesIO(ob)) as zo:
        assert z.testzip() is None
        assert z.namelist()[:len(zo.namelist())] == zo.namelist(), 'order of the outer entries changed'
        changed = [n for n in zo.namelist() if not n.endswith('/') and z.read(n) != zo.read(n)]
        assert not changed, changed[:5]
        assert sha(z.read(path)) == sha(nb), 'the port inside is not the port jar'
        assert json.loads(z.read('META-INF/jarjar/metadata.json')) == meta
        added = [n for n in z.namelist() if n not in set(zo.namelist())]
        with zipfile.ZipFile(io.BytesIO(z.read(path))) as inner:
            assert inner.testzip() is None and 'META-INF/mods.toml' in inner.namelist()
    out.parent.mkdir(parents=True, exist_ok=True)
    out.write_bytes(data)
    receipt = {'outer': {outer.name: sha(ob)}, 'nested': {nested.name: sha(nb)}, 'added': added, 'metadata': meta,
               'out': {'file': out.name, 'sha256': sha(data), 'bytes': len(data), 'entries': len(zipfile.ZipFile(io.BytesIO(data)).namelist())},
               'versions': {'dreamland_expansion': toml_version(ob, 'dreamland_expansion'), 'dreamland': toml_version(nb, 'dreamland')}}
    if (ROOT / 'kit').is_dir():          # in our project folder; a copy of this script in a release kit writes no receipt
        (HERE / 'one.json').write_text(json.dumps(receipt, indent=1), encoding='utf-8')
    print('%s  %d bytes  sha256 %s' % (out.name, len(data), sha(data)))
    print('outer entries kept: %d, added: %s' % (len(zipfile.ZipFile(io.BytesIO(ob)).namelist()), added))
    print('inside: dreamland %s, range %s' % (meta['jars'][0]['version']['artifactVersion'], meta['jars'][0]['version']['range']))
    return 0


if __name__ == '__main__':
    sys.exit(main())
