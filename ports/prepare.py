"""Materialize one standalone project without modifying the 1.21.11 sources."""
import json
from pathlib import Path
import shutil
import sys

ports = Path(__file__).resolve().parent
root = ports.parent
versions = json.loads((ports / 'versions.json').read_text())
if len(sys.argv) != 2 or sys.argv[1] not in versions:
    sys.exit('Choose a target: ' + ', '.join(versions))
version = sys.argv[1]
config = versions[version]
modern = version.startswith('26.')
out = root / 'build' / ('port-' + version)
if out.exists():
    sys.exit(f'{out} already exists. Move it aside before generating a fresh project.')
out.mkdir(parents=True)
for name in ['gradlew', 'gradlew.bat', 'settings.gradle']:
    shutil.copy2(root / name, out / name)
for name in ['src', 'gradle']:
    shutil.copytree(root / name, out / name)
java = out / 'src/main/java'
for path, source in config['sources'].items():
    if source is None:
        (java / path).unlink()
    else:
        shutil.copy2(ports / source / path, java / path)
if not modern:
    sparks = java / 'legacy/mixin/Sparks.java'
    code = sparks.read_text().replace('Identifier', 'ResourceLocation')
    if int(version.split('.')[2] if version.count('.') == 2 else 0) < 9:
        code = code.replace('ResourceLocation.parse("minecraft:particles")','TextureAtlas.LOCATION_PARTICLES')
        code = code.replace('Minecraft.getInstance().getAtlasManager().getAtlasOrThrow(',
                            '(TextureAtlas) Minecraft.getInstance().getTextureManager().getTexture(')
    sparks.write_text(code)
resources = out / 'src/main/resources'
metadata = resources / 'fabric.mod.json'
data = json.loads(metadata.read_text())
data['version'] = '0.1.2+' + version
data['depends']['minecraft'] = version
if modern:
    data['depends']['java'] = '>=25'
metadata.write_text(json.dumps(data, indent=2))
mixins = resources / 'legacy.mixins.json'
data = json.loads(mixins.read_text())
data['client'] = [p.stem for p in sorted((java / 'legacy/mixin').glob('*.java'))]
mixins.write_text(json.dumps(data, indent=2))
build = (root / 'build.gradle').read_text()
build = build.replace('0.141.3+1.21.11', config['api']).replace('1.21.11', version)
build = build.replace('17.0.0', config['menu'])
if modern:
    build = build.replace("'fabric-loom' version '1.14.10'", "'net.fabricmc.fabric-loom' version '1.19.7'")
    build = build.replace(' mappings loom.officialMojangMappings()', '')
    build = build.replace('modImplementation', 'implementation').replace('modCompileOnly', 'compileOnly')
    build = build.replace('of(21)', 'of(25)').replace('loader:0.18.4', 'loader:0.20.1')
    wrapper = out / 'gradle/wrapper/gradle-wrapper.properties'
    wrapper.write_text(wrapper.read_text().replace('9.2.1-bin', '9.8.2-bin'))
(out / 'build.gradle').write_text(build)
print(out)
