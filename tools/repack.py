"""Recompress with Zopfli and place the resource table first for four-byte alignment."""
from pathlib import Path
import sys
import zipfile
import zopfli.zlib


class Deflater:
    def __init__(self):
        self.data = bytearray()

    def compress(self, chunk):
        self.data.extend(chunk)
        return b""

    def flush(self):
        # A ZIP entry uses raw deflate without the zlib header or checksum.
        return zopfli.zlib.compress(bytes(self.data), numiterations=100)[2:-4]


def repack(source, dest):
    with zipfile.ZipFile(source) as src, zipfile.ZipFile(dest, "w") as out:
        names = src.namelist()
        names.remove("resources.arsc")
        out.writestr("resources.arsc", src.read("resources.arsc"))
        for name in names:
            if name != "META-INF/com/android/build/gradle/app-metadata.properties":
                data = src.read(name)
                if name == "classes.dex" and len(sys.argv) == 4:
                    data = Path(sys.argv[3]).read_bytes()
                out.writestr(name, data, zipfile.ZIP_DEFLATED)
    with zipfile.ZipFile(dest) as check:
        assert check.testzip() is None


# Python 3.12's ZipFile owns the ZIP headers, CRCs and central directory.
zipfile._get_compressor = lambda method, level=None: Deflater() if method else None
repack(Path(sys.argv[1]), Path(sys.argv[2]))
