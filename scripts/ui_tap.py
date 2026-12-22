#!/usr/bin/env python3
"""Toca en pantalla un elemento del emulador por texto, descripcion o indice de EditText."""
import re
import subprocess
import sys
import xml.etree.ElementTree as ET


def dump():
    subprocess.run(["adb", "shell", "uiautomator", "dump", "/sdcard/ui.xml"],
                   check=False, capture_output=True)
    out = subprocess.run(["adb", "shell", "cat", "/sdcard/ui.xml"],
                         check=True, capture_output=True, text=True).stdout
    return out


def center(bounds):
    m = re.match(r"\[(\d+),(\d+)\]\[(\d+),(\d+)\]", bounds)
    x1, y1, x2, y2 = (int(v) for v in m.groups())
    return (x1 + x2) // 2, (y1 + y2) // 2


def main():
    mode = sys.argv[1]
    value = sys.argv[2] if len(sys.argv) > 2 else ""
    xml = dump()
    root = ET.fromstring(xml)
    nodes = list(root.iter("node"))
    target = None
    if mode == "text":
        for n in nodes:
            label = (n.get("text") or "") + "|" + (n.get("content-desc") or "")
            if value.lower() in label.lower():
                target = n
                break
    elif mode == "edittext":
        edits = [n for n in nodes if n.get("class", "").endswith("EditText")]
        idx = int(value) if value else 0
        if len(edits) > idx:
            target = edits[idx]
    elif mode == "resid":
        for n in nodes:
            if value.lower() in (n.get("resource-id") or "").lower():
                target = n
                break
    elif mode == "edittext_last":
        edits = [n for n in nodes if n.get("class", "").endswith("EditText")]
        if edits:
            target = edits[-1]
    if mode == "xy":
        x, y = (int(v) for v in value.split(","))
        subprocess.run(["adb", "shell", "input", "tap", str(x), str(y)], check=False)
        print("TOCADO xy", x, y)
        return
    if target is None:
        print("NO_ENCONTRADO", mode, value)
        sys.exit(2)
    x, y = center(target.get("bounds"))
    subprocess.run(["adb", "shell", "input", "tap", str(x), str(y)], check=False)
    print("TOCADO", mode, value, x, y)


if __name__ == "__main__":
    main()
