#!/usr/bin/env python3
"""Static architecture checks; compilation is handled separately by Android CI."""
import json
import re
from pathlib import Path
from collections import defaultdict

ROOT = Path(__file__).resolve().parents[1]
modules = json.loads((ROOT / 'docs/modular-architecture.json').read_text())
settings = (ROOT / 'settings.gradle.kts').read_text()
errors = []
actual = {}
namespaces = {}
# Names of top-level types (not local/nested/private declarations).
type_pattern = re.compile(r'(?m)^(?:(?:public|internal|open|abstract|sealed|data|enum|value|annotation|actual|expect|fun)\s+)*(?:class|object|interface|typealias)\s+([A-Za-z_]\w*)')
package_pattern = re.compile(r'(?m)^package\s+([\w.]+)')
owners = {}
source_files = []
for name, info in modules.items():
    directory = ROOT / info['path']
    gradle = directory / 'build.gradle.kts'
    if not gradle.is_file():
        errors.append(f'{name}: missing Gradle build file')
        continue
    if f'include("{name}")' not in settings:
        errors.append(f'{name}: not included in settings')
    text = gradle.read_text()
    declared = set(re.findall(r'project\("(:[^"\n]+)"\)', text))
    actual[name] = declared
    if declared != set(info['dependencies']):
        errors.append(f'{name}: expected {info["dependencies"]}, found {sorted(declared)}')
    namespace = re.search(r'namespace\s*=\s*"([^"]+)"', text)
    if not namespace:
        errors.append(f'{name}: missing namespace')
    elif namespace.group(1) in namespaces:
        errors.append(f'{name}: duplicate namespace {namespace.group(1)}')
    else:
        namespaces[namespace.group(1)] = name
    if name != ':app' and 'alias(libs.plugins.android.application)' in text:
        errors.append(f'{name}: only :app may apply the application plugin')
    if name != ':app' and ':app' in declared:
        errors.append(f'{name}: reverse dependency on application')
    for file in sorted((directory / 'src/main').rglob('*.kt')):
        source_files.append((name, file))
        content = file.read_text()
        pkg = package_pattern.search(content)
        if not pkg:
            continue
        for type_name in type_pattern.findall(content):
            fq = pkg.group(1) + '.' + type_name
            if fq in owners:
                errors.append(f'duplicate top-level type: {fq}: {owners[fq][1]} and {file.relative_to(ROOT)}')
            owners[fq] = (name, file.relative_to(ROOT))

visited = set()
active = set()
def walk(name):
    if name in active:
        errors.append(f'cycle at {name}')
        return
    if name in visited:
        return
    active.add(name)
    for dep in actual.get(name, set()):
        if dep not in modules:
            errors.append(f'{name}: unknown project {dep}')
        else:
            walk(dep)
    active.remove(name)
    visited.add(name)
for name in modules:
    walk(name)

# Check explicit references to project-owned types, including fully qualified calls.
# Unqualified same-package references still require the Kotlin compiler to verify.
for name, file in source_files:
    text = file.read_text()
    refs = re.findall(r'\b(?:io\.github\.nemynew\.expressiveweather|com\.kyant\.backdrop)(?:\.[A-Za-z_]\w*)+', text)
    for ref in set(refs):
        candidate = ref
        while '.' in candidate:
            if candidate in owners:
                owner, _ = owners[candidate]
                if owner != name and owner not in actual.get(name, set()):
                    errors.append(f'{file.relative_to(ROOT)}: {ref} is owned by undeclared dependency {owner}')
                break
            candidate = candidate.rsplit('.', 1)[0]

if errors:
    print('\n'.join(sorted(set(errors))))
    raise SystemExit(1)
print(f'Architecture OK: {len(modules)} Android modules, {sum(len(v) for v in actual.values())} project dependency edges, {len(source_files)} main Kotlin files; no dependency cycles or undeclared explicit type references.')
