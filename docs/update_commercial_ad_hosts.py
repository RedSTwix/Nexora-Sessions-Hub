"""Refresh the reviewed commercial-ad hostname subset from EasyList."""
import argparse
import hashlib
import pathlib
import re
import tempfile
import urllib.request

ROOT = pathlib.Path(__file__).resolve().parents[1]
DEST = ROOT / "app/src/main/res/raw/commercial_ad_hosts.txt"
SOURCE = "https://raw.githubusercontent.com/easylist/easylist/master/easylist/easylist_adservers.txt"
MAX_BYTES = 8 * 1024 * 1024
# Only reviewed commercial advertising hosts. Expansion requires review.
APPROVED = frozenset("""
adexchangeclear.com
adexchangecloud.com
adexchangedirect.com
adexchangegate.com
adexchangeguru.com
adexchangemachine.com
adexchangeprediction.com
adexchangerapid.com
adexchangetracker.com
adnetworkperformance.com
adnxs.com
adnxs.net
ads.lemmatechnologies.com
ads.samsung.com
ads2550.bid
adserverplus.com
adserverpub.com
adservicemedia.dk
advertiserubyproximity.com
advertiserurl.com
advertiseserve.com
advertising-cdn.com
advertisingiq.com
""".split())
RULE = re.compile(r"\|\|([a-z0-9.-]+)\^")

def select(source):
    hosts = set()
    for line in source.decode("utf-8-sig", errors="strict").splitlines():
        match = RULE.fullmatch(line.strip())
        if match and match.group(1) in APPROVED:
            hosts.add(match.group(1))
    if len(hosts) < len(APPROVED) // 2:
        raise ValueError("Unexpectedly small upstream match count; keeping previous list")
    return sorted(hosts)

def refresh(source, dest, check=False):
    if len(source) > MAX_BYTES:
        raise ValueError("Upstream response too large")
    hosts = select(source)
    old = dest.read_text(encoding="utf-8")
    previous = [line.strip() for line in old.splitlines()
                if line.strip() and not line.lstrip().startswith("#")]
    if hosts == previous:
        print(f"No changes: {len(hosts)} approved hosts")
        return False
    print(f"Proposed update: {len(previous)} -> {len(hosts)} approved hosts")
    if check:
        return True
    header = (
        "# Commercial advertising hosts, conservative subset of EasyList\n"
        "# Source: https://github.com/easylist/easylist/blob/master/easylist/easylist_adservers.txt\n"
        "# Upstream SHA-256: " + hashlib.sha256(source).hexdigest() + "\n"
        "# Copyright EasyList contributors. CC BY-SA 3.0 (or later).\n"
        "# License: https://easylist.to/pages/licence.html\n"
        "# https://creativecommons.org/licenses/by-sa/3.0/\n"
        "# Adaptation: exact intersection of unconditional host rules and reviewed commercial hosts.\n"
    )
    with tempfile.NamedTemporaryFile(mode="w", encoding="utf-8", newline="\n",
                                     dir=dest.parent, delete=False) as handle:
        tmp = pathlib.Path(handle.name)
        handle.write(header + "\n".join(hosts) + "\n")
    try:
        tmp.replace(dest)
    finally:
        tmp.unlink(missing_ok=True)
    return True

def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--check", action="store_true", help="Report without changing files")
    parser.add_argument("--source-file", type=pathlib.Path, help="Use a local test snapshot")
    args = parser.parse_args()
    if args.source_file:
        with args.source_file.open("rb") as handle:
            data = handle.read(MAX_BYTES + 1)
    else:
        request = urllib.request.Request(SOURCE, headers={"User-Agent": "Nexora-ad-list-maintenance/1"})
        with urllib.request.urlopen(request, timeout=30) as response:
            data = response.read(MAX_BYTES + 1)
    refresh(data, DEST, args.check)

if __name__ == "__main__":
    main()
