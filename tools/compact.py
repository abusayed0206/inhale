"""Remove optional v2 padding to save space without changing the signed payload."""
from pathlib import Path
from struct import pack, unpack_from
import sys
import zipfile

apk = Path(sys.argv[1])
data = apk.read_bytes()
with zipfile.ZipFile(apk) as archive:
    directory = archive.start_dir

# AGP writes a ZIP without a comment, with v2 followed by verity padding.
assert data[-22:-18] == b"PK\x05\x06" and data[-2:] == b"\0\0"
assert data[directory - 16:directory] == b"APK Sig Block 42"
size, = unpack_from("<Q", data, directory - 24)
start = directory - size - 8
length, block_id = unpack_from("<QI", data, start + 8)
assert block_id == 0x7109871A
end = start + 16 + length
if end == directory - 24:
    sys.exit(0)
padding, pad_id = unpack_from("<QI", data, end)
assert pad_id == 0x42726577 and end + padding + 8 == directory - 24

# The v2 digest excludes the signing block and uses its start as the
# directory offset. Keep the signed bytes intact and update ZIP offsets.
size_field = pack("<Q", end - start + 16)
apk.write_bytes(data[:start] + size_field + data[start + 8:end] + size_field
                + data[directory - 16:-6] + pack("<I", end + 24) + data[-2:])
