import os
import sys
import zipfile

src, dst = sys.argv[1], sys.argv[2]
files = []
for r, d, fs in os.walk(src):
    for f in fs:
        p = os.path.join(r, f)
        files.append((os.path.relpath(p, src), p))
with zipfile.ZipFile(dst, "w", zipfile.ZIP_DEFLATED) as z:
    for name, p in sorted(files):
        if name == "resources.arsc":
            zi = zipfile.ZipInfo(name)
            zi.compress_type = zipfile.ZIP_STORED
            z.writestr(zi, open(p, "rb").read())
        else:
            z.write(p, name)
print("packed", len(files))
