#!/usr/bin/env python3
"""Проверка отсутствия захардкоженных русских строк в Compose UI.

Сканирует `app/src/main/java/com/example/myapplication/ui/**/*.kt`, кроме
ViewModel-файлов (`*ViewModel.kt`): сообщения ViewModel/доменных ошибок
формируются вне Compose-слоя. Пользовательские строки Compose должны быть в
`strings.xml`/`plurals` и подключаться через `stringResource`/`pluralStringResource`.

Исключения для технических литералов перечисляются в ALLOWED_LITERALS.
Запуск: python3 scripts/check_ui_strings.py
"""

from pathlib import Path
import re
import sys

ROOT = Path(__file__).resolve().parent.parent
UI_DIR = ROOT / "app/src/main/java/com/example/myapplication/ui"
CYRILLIC = re.compile(r"[А-Яа-яЁё]")
STRING_LITERAL = re.compile(r'"(?:[^"\\]|\\.)*"')

# (относительный путь от корня, точный литерал): причина исключения.
ALLOWED_LITERALS = {}

errors = []


def rel(path):
    return str(path.relative_to(ROOT))


def check_file(path):
    if path.name.endswith("ViewModel.kt"):
        return
    text = path.read_text(encoding="utf-8")
    for number, line in enumerate(text.splitlines(), 1):
        code = line.split("//", 1)[0]
        for literal in STRING_LITERAL.findall(code):
            if not CYRILLIC.search(literal):
                continue
            if (rel(path), literal) in ALLOWED_LITERALS:
                continue
            errors.append(
                f"{rel(path)}:{number}: захардкоженная русская строка {literal}; "
                "вынесите её в strings.xml/plurals и используйте stringResource"
            )


def main():
    if not UI_DIR.is_dir():
        print("ERROR: не найден каталог UI:", rel(UI_DIR))
        return 1
    for path in sorted(UI_DIR.rglob("*.kt")):
        if path.name.endswith("ViewModel.kt"):
            continue
        check_file(path)
    if errors:
        for error in errors:
            print("ERROR:", error)
        return 1
    print("OK: захардкоженных пользовательских строк в Compose UI не найдено")
    return 0


if __name__ == "__main__":
    sys.exit(main())
