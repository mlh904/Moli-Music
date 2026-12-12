#!/usr/bin/env bash
# Outer build host terminal only: import the prepared local commit; never reset, build, push or tag.
set -euo pipefail
repo=$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")/../.." && pwd)
cd -- "$repo"
base=cd57a6567f607d60054f1de0aa6e0384537e175f
bundle=${1:-.codex-work/round22.bundle}
if [[ $(git rev-parse HEAD) != "$base" ]]; then
    echo 'HEAD must still be round 21 (cd57a656); no repository changes made.' >&2
    exit 1
fi
git bundle verify "$bundle"
git fetch --no-tags "$bundle" refs/heads/main
commit=$(git rev-parse FETCH_HEAD)
if [[ $(git show -s --format=%P "$commit") != "$base" ]]; then
    echo 'Bundle must contain exactly one child commit of round 21.' >&2
    exit 1
fi
mapfile -d '' -t paths < <(git diff-tree --no-commit-id --name-only -r -z "$base" "$commit")
git add -A -- "${paths[@]}"
git diff --cached --exit-code "$commit" --
git diff --exit-code --
git update-ref -m 'round22: import verified local commit' HEAD "$commit" "$base"
git log -1 --format='%H %s'
git status --short
