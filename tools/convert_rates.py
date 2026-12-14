#!/usr/bin/env python3
"""Turn the Utah State Tax Commission's quarterly combined rate chart into the app's rate table.

Usage:
    python3 tools/convert_rates.py 27q1combined.xlsx [app/src/main/assets/rates.csv]

Download the chart from https://tax.utah.gov/sales/rates ("Combined XLSX" for the quarter),
run this script, then rebuild and reinstall the app. Standard library only.

Output format (read by the app):
    effective,YYYY-MM-DD
    name,county,code,rate      <- one row per rate area; rate in hundredths of a percent (7.45% = 745)
"""
import csv
import datetime
import re
import sys
import xml.etree.ElementTree as ET
import zipfile

NS = {"m": "http://schemas.openxmlformats.org/spreadsheetml/2006/main"}
CODE = re.compile(r"^\d\d-\d\d\d$")


def read_rows(path):
    with zipfile.ZipFile(path) as z:
        shared = []
        if "xl/sharedStrings.xml" in z.namelist():
            for si in ET.fromstring(z.read("xl/sharedStrings.xml")).findall("m:si", NS):
                shared.append("".join(t.text or "" for t in si.iter(f"{{{NS['m']}}}t")))
        sheet = sorted(n for n in z.namelist() if re.fullmatch(r"xl/worksheets/sheet\d+\.xml", n))[0]
        for row in ET.fromstring(z.read(sheet)).iter(f"{{{NS['m']}}}row"):
            cells = {}
            for c in row.findall("m:c", NS):
                col = re.sub(r"\d", "", c.get("r"))
                v = c.find("m:v", NS)
                if v is not None:
                    text = v.text or ""
                else:
                    text = "".join(t.text or "" for t in c.iter(f"{{{NS['m']}}}t"))
                if c.get("t") == "s":
                    text = shared[int(text)]
                cells[col] = text.strip()
            yield cells


def convert(path):
    rows = list(read_rows(path))
    effective = None
    for r in rows:
        m = re.search(r"in effect as of\s+(.+)$", r.get("E", ""), re.I)
        if m:
            effective = datetime.datetime.strptime(m.group(1).strip(), "%B %d, %Y").date().isoformat()
            break
    if not effective:
        sys.exit("Could not find the chart's 'Rates In effect as of ...' date")

    areas = []
    for r in rows:
        code = r.get("C", "")
        if not CODE.match(code):
            continue
        try:
            rate = round(float(r.get("Z", "")) * 10000)
        except ValueError:
            continue  # footnote rows (e.g. fire district notes) carry no total rate
        areas.append((" ".join(r.get("A", "").split()), code, rate))

    counties = {code[:2]: re.sub(r" County$", "", name) for name, code, _ in areas if code.endswith("-000")}
    seen, out = set(), []
    for name, code, rate in areas:
        if code in seen:
            continue
        seen.add(code)
        out.append((name, counties.get(code[:2], ""), code, rate))

    names = [a[0] for a in out]
    dupes = {n for n in names if names.count(n) > 1}
    if dupes:
        sys.exit(f"Rate area names are not unique: {sorted(dupes)}")
    if not 300 <= len(out) <= 600:
        sys.exit(f"Unexpected number of rate areas: {len(out)}")
    return effective, out


def main():
    if len(sys.argv) not in (2, 3):
        sys.exit(__doc__)
    effective, areas = convert(sys.argv[1])
    dest = sys.argv[2] if len(sys.argv) == 3 else "app/src/main/assets/rates.csv"
    with open(dest, "w", newline="") as f:
        w = csv.writer(f, lineterminator="\n")
        w.writerow(["effective", effective])
        w.writerows(areas)
    print(f"Wrote {len(areas)} rate areas effective {effective} to {dest}")


if __name__ == "__main__":
    main()
