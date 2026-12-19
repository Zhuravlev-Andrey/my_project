#!/usr/bin/env python3
"""Проверка согласованности документации проекта.

Проверяет:
- наличие обязательных файлов методологии;
- согласованность активного этапа в roadmap/current;
- уникальность и полноту идентификаторов C-NN, R-NN;
- реестр ADR и статусы ADR;
- относительные markdown-ссылки в docs/, AGENTS.md и README.md.

Только стандартная библиотека; запуск: python3 scripts/check_docs.py
"""

from pathlib import Path
import re
import sys

ROOT = Path(__file__).resolve().parent.parent
errors = []

REQUIRED_FILES = [
    "AGENTS.md",
    "README.md",
    "docs/README.md",
    "docs/methodology.md",
    "docs/state/current.md",
    "docs/state/roadmap.md",
    "docs/state/open-questions.md",
    "docs/state/conflicts.md",
    "docs/product/decisions.md",
    "docs/architecture/adr/README.md",
    "openspec/config.yaml",
]


def rel(path):
    return str(path.relative_to(ROOT))


def read(path):
    return (ROOT / path).read_text(encoding="utf-8")


def check_required():
    for path in REQUIRED_FILES:
        if not (ROOT / path).exists():
            errors.append("нет обязательного файла: " + path)


def check_stage():
    roadmap = read("docs/state/roadmap.md")
    active = []
    for line in roadmap.splitlines():
        m = re.match(r"^\|\s*(\d+)\s*\|[^|]+\|\s*(in progress|blocked)\s*\|", line)
        if m:
            active.append(m.group(1))
    if len(active) > 1:
        errors.append("в roadmap.md несколько активных этапов: " + ", ".join(active))
        return
    if not active:
        return
    stage = active[0]
    current = read("docs/state/current.md")
    current_lines = len(current.splitlines())
    if current_lines > 200:
        errors.append(
            "docs/state/current.md должен быть срезом (не журналом): %d строк, предел 200; "
            "подробную историю веди в openspec/changes/archive/ и решениях" % current_lines
        )
    if not re.search(r"Этап\s+" + re.escape(stage) + r"\b", current, re.IGNORECASE):
        errors.append(
            "этап %s активен в roadmap.md, но не найден в docs/state/current.md" % stage
        )


def check_conflicts():
    conflicts = read("docs/state/conflicts.md")
    ids = set()
    allowed = {"открыто", "ждёт решения", "решено", "закрыто"}
    for line in conflicts.splitlines():
        parts = [c.strip() for c in line.strip().strip("|").split("|")]
        if len(parts) < 6 or not re.fullmatch(r"C-\d+", parts[0]):
            continue
        cid, status, verdict = parts[0], parts[2].lower(), parts[4]
        if cid in ids:
            errors.append("дубликат идентификатора в conflicts.md: " + cid)
        ids.add(cid)
        if status not in allowed:
            errors.append("неизвестный статус %s у %s" % (status, cid))
        if status == "закрыто" and not verdict:
            errors.append("у закрытого %s пустое поле «Итог и правило»" % cid)
    if not ids:
        errors.append("в docs/state/conflicts.md нет записей C-NN")
    scan_files = [ROOT / "AGENTS.md", ROOT / "README.md"]
    scan_files += [p for p in (ROOT / "docs").rglob("*.md")]
    scan_files += [p for p in (ROOT / "openspec").rglob("*.md")]
    for path in scan_files:
        text = path.read_text(encoding="utf-8")
        for token in set(re.findall(r"\bC-\d+\b", text)):
            if token not in ids:
                errors.append(
                    "%s: ссылка на %s отсутствует в docs/state/conflicts.md"
                    % (rel(path), token)
                )


def check_decisions():
    decisions = read("docs/product/decisions.md")
    ids = set()
    for line in decisions.splitlines():
        m = re.match(r"^\|\s*(R-\d+)\s*\|", line)
        if not m:
            continue
        rid = m.group(1)
        if rid in ids:
            errors.append("дубликат идентификатора в decisions.md: " + rid)
        ids.add(rid)
    scan_files = [ROOT / "AGENTS.md", ROOT / "README.md"]
    scan_files += [p for p in (ROOT / "docs").rglob("*.md")]
    scan_files += [p for p in (ROOT / "openspec").rglob("*.md")]
    for path in scan_files:
        text = path.read_text(encoding="utf-8")
        for token in set(re.findall(r"\bR-\d+\b", text)):
            if token not in ids:
                errors.append(
                    "%s: ссылка на %s отсутствует в docs/product/decisions.md"
                    % (rel(path), token)
                )


def check_adr():
    adr_dir = ROOT / "docs/architecture/adr"
    registry = read("docs/architecture/adr/README.md")
    linked = set(re.findall(r"\]\((ADR-\d+[^)]*\.md)\)", registry))
    actual = {p.name for p in adr_dir.glob("ADR-*.md")}
    for name in sorted(linked - actual):
        errors.append("в реестре ADR указан отсутствующий файл: " + name)
    for name in sorted(actual - linked):
        errors.append("ADR не добавлен в docs/architecture/adr/README.md: " + name)
    allowed = ("принято", "предложено", "отложено", "отклонено")
    for path in sorted(adr_dir.glob("ADR-*.md")):
        text = path.read_text(encoding="utf-8")
        m = re.search(r"^- Статус:\s*(.+)$", text, re.MULTILINE)
        if not m:
            errors.append("%s: не найден статус ADR" % rel(path))
            continue
        status = m.group(1).strip().lower()
        if not status.startswith(allowed):
            errors.append("%s: неизвестный статус ADR: %s" % (rel(path), status))
        for ref in set(re.findall(r"ADR-\d+", m.group(1))):
            if not any(p.name.startswith(ref + "-") for p in adr_dir.glob("ADR-*.md")):
                errors.append("%s: статус ссылается на отсутствующий %s" % (rel(path), ref))


def check_links():
    files = [ROOT / "AGENTS.md", ROOT / "README.md"]
    files += [p for p in (ROOT / "docs").rglob("*.md")]
    link_re = re.compile(r"\[[^\]]*\]\(([^)]+)\)")
    for path in files:
        text = path.read_text(encoding="utf-8")
        in_code = False
        for line in text.splitlines():
            if line.strip().startswith("```"):
                in_code = not in_code
                continue
            if in_code:
                continue
            for target in link_re.findall(line):
                target = target.strip().strip("<>")
                if not target or target.startswith(("http://", "https://", "mailto:", "#")):
                    continue
                target = target.split("#", 1)[0]
                if not target:
                    continue
                resolved = (path.parent / target).resolve()
                try:
                    resolved.relative_to(ROOT.resolve())
                except ValueError:
                    errors.append(
                        "%s: ссылка выходит за пределы репозитория: %s"
                        % (rel(path), target)
                    )
                    continue
                if not resolved.exists():
                    errors.append(
                        "%s: битая ссылка: %s" % (rel(path), target)
                    )


def main():
    check_required()
    if errors:
        for err in errors:
            print("ERROR:", err)
        return 1
    check_stage()
    check_conflicts()
    check_decisions()
    check_adr()
    check_links()
    if errors:
        for err in errors:
            print("ERROR:", err)
        return 1
    print("OK: проверка согласованности документации пройдена")
    return 0


if __name__ == "__main__":
    sys.exit(main())
