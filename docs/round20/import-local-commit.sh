#!/usr/bin/env bash
# Run in the outer build host terminal: only imports the prepared local commit, never resets or builds.
set -euo pipefail
round20_root=$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")/../.." && pwd)
cd -- "$round20_root"
round20_base=1e0f4e12cc45e1ed3fa3b4ac0ace54c4fdcd321d
round20_bundle=${1:-.codex-work/round20.bundle}
if [[ $(git rev-parse HEAD) != "$round20_base" ]]; then
    echo 'HEAD must still be round 19 (1e0f4e1); no repository changes made.' >&2
    exit 1
fi
git bundle verify "$round20_bundle"
git fetch --no-tags "$round20_bundle" HEAD
round20_commit=$(git rev-parse FETCH_HEAD)
if [[ $(git show -s --format=%P "$round20_commit") != "$round20_base" ]]; then
    echo 'Bundle must contain exactly one child commit of round 19.' >&2
    exit 1
fi
mapfile -d '' -t round20_paths < <(git diff-tree --no-commit-id --name-only -r -z "$round20_base" "$round20_commit")
git add -A -- "${round20_paths[@]}"
# Both the complete index and tracked worktree must match the prepared commit.
git diff --cached --exit-code "$round20_commit" --
git diff --exit-code --
git update-ref -m 'round20: import verified local commit' HEAD "$round20_commit" "$round20_base"
git log -1 --format='%H %s'
git status --short
