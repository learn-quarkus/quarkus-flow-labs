#!/usr/bin/env bash
set -euo pipefail

repo_root="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
source_dir="$repo_root/.pages-src"
site_dir="$repo_root/site"

rm -rf "$source_dir" "$site_dir"
mkdir -p "$source_dir/labs" "$source_dir/stylesheets"

cp "$repo_root/docs-site/index.md" "$source_dir/index.md"
cp "$repo_root/docs-site/stylesheets/extra.css" "$source_dir/stylesheets/extra.css"
for stage in \
  01-first-workflow \
  02-deterministic-triage \
  03-ai-assisted-analysis \
  04-event-driven-approval \
  05-durable-execution
do
  cp -R "$repo_root/labs/$stage" "$source_dir/labs/$stage"
done

mkdocs build --strict --config-file "$repo_root/mkdocs.yml"

