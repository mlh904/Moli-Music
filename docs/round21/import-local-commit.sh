#!/usr/bin/env bash
# Outer build host terminal only: import the prepared local commit; never reset, build, push or tag.
set -euo pipefail
repo=$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")/../.." && pwd)
cd -- "$repo"
base=0a7f6640cc02606813a53fd466c5b0ade7533fa9
bundle=${1:-.codex-work/round21.bundle}
if [[ $(git rev-parse HEAD) != "$base" ]]; then
    echo 'HEAD must still be round 20 (0a7f664); no repository changes made.' >&2
    exit 1
fi
git bundle verify "$bundle"
git fetch --no-tags "$bundle" HEAD
commit=$(git rev-parse FETCH_HEAD)
if [[ $(git show -s --format=%P "$commit") != "$base" ]]; then
    echo 'Bundle must contain exactly one child commit of round 20.' >&2
    exit 1
fi
mapfile -d '' -t paths < <(git diff-tree --no-commit-id --name-only -r -z "$base" "$commit")
git add -A -- "${paths[@]}"
git diff --cached --exit-code "$commit" --
git diff --exit-code --
git update-ref -m 'round21: import verified local commit' HEAD "$commit" "$base"
git log -1 --format='%H %s'
git status --short
