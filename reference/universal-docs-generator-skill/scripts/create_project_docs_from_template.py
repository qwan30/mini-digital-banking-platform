#!/usr/bin/env python3
"""
Copy the reusable docs template into a new project folder and replace basic placeholders.

Usage:
  python scripts/create_project_docs_from_template.py --target ../my-project --name "My Project" --owner "Team" --author "Quan"
"""

from pathlib import Path
import argparse
import shutil
from datetime import date


def replace_in_file(path: Path, replacements: dict):
    if path.is_file() and path.suffix in {'.md', '.yaml', '.yml', '.json', '.txt'}:
        text = path.read_text(encoding='utf-8')
        for key, value in replacements.items():
            text = text.replace(key, value)
        path.write_text(text, encoding='utf-8')


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument('--target', required=True, help='Target project directory')
    parser.add_argument('--name', required=True, help='Project name')
    parser.add_argument('--owner', default='TBD', help='Project owner')
    parser.add_argument('--author', default='TBD', help='Author')
    parser.add_argument('--version', default='0.1', help='Documentation version')
    args = parser.parse_args()

    root = Path(__file__).resolve().parents[1]
    source_docs = root / 'docs'
    target = Path(args.target).resolve()
    target_docs = target / 'docs'

    if target_docs.exists():
        raise SystemExit(f'Target docs folder already exists: {target_docs}')

    target.mkdir(parents=True, exist_ok=True)
    shutil.copytree(source_docs, target_docs)

    replacements = {
        '{{PROJECT_NAME}}': args.name,
        '{{OWNER}}': args.owner,
        '{{AUTHOR}}': args.author,
        '{{VERSION}}': args.version,
        '{{DATE}}': date.today().isoformat(),
        '{{TBD}}': 'TBD',
    }

    for path in target_docs.rglob('*'):
        replace_in_file(path, replacements)

    print(f'Created docs template at: {target_docs}')


if __name__ == '__main__':
    main()
