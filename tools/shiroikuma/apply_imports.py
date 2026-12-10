#!/usr/bin/env python3
"""白い熊 車: switch upstream's Material widget imports to the fork's drop-ins.

The fork keeps upstream's screens as upstream wrote them and changes only which widget a name
means: `import androidx.compose.material3.Switch` becomes `import shiroikuma.kuruma.m3.Switch`,
and so on for every name in NAMES. The drop-ins (app/src/main/java/shiroikuma/kuruma/m3/SkM3.kt)
draw the black-yellow widget where the fork's look is on and Material's own where it is off.

Run it again after every upstream sync:

    tools/shiroikuma/apply_imports.py            # rewrite
    tools/shiroikuma/apply_imports.py --check    # report only; must print "0 files"
"""
import pathlib
import re
import sys

NAMES = ["AlertDialog", "Button", "Checkbox", "DropdownMenuItem", "FilterChip", "OutlinedButton", "RadioButton", "Slider", "Switch", "TextButton"]
ROOT = pathlib.Path(__file__).resolve().parents[2] / "app" / "src" / "main" / "java" / "net"
PATTERN = re.compile(r"^import androidx\.compose\.material3\.(" + "|".join(NAMES) + r")$", re.M)


def main() -> int:
    check = "--check" in sys.argv[1:]
    changed = 0
    for path in sorted(ROOT.rglob("*.kt")):
        text = path.read_text(encoding="utf-8")
        new = PATTERN.sub(r"import shiroikuma.kuruma.m3.\1", text)
        if new != text:
            changed += 1
            print(("would change " if check else "changed ") + str(path.relative_to(ROOT.parents[4])))
            if not check:
                path.write_text(new, encoding="utf-8")
    print(f"{changed} files")
    return 1 if check and changed else 0


if __name__ == "__main__":
    sys.exit(main())
