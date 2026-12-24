#!/usr/bin/env bash
# Outer build host terminal only: import one prepared local commit. No reset, build, push or tag.
set -euo pipefail
script_dir=$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)
if git -C "$script_dir/../.." rev-parse --show-toplevel >/dev/null 2>&1; then
    repo=$(git -C "$script_dir/../.." rev-parse --show-toplevel)
else
    # Clean mode supports a helper copied outside the repository; run from repo root.
    repo=$(pwd)
fi
cd -- "$repo"
base=fb4784b59967565f56b7007331cd474b0a955c87
mode=clean
bundle=.codex-work/round1.bundle
if [[ ${1:-} == --prepared ]]; then
    mode=prepared
    bundle=${2:-.codex-work/round1.bundle}
elif [[ $# -gt 0 ]]; then
    bundle=$1
fi

if [[ $(git rev-parse --verify HEAD) != "$base" ]]; then
    echo 'HEAD must still be Moli Music 1.2.5 (fb4784b); no repository changes made.' >&2
    exit 1
fi
if [[ ! -f $bundle ]]; then
    echo "Missing bundle: $bundle" >&2
    exit 1
fi
if [[ $mode == clean && -n $(git status --porcelain=v1 --untracked-files=all) ]]; then
    echo 'Clean mode requires an empty worktree/index. Copy this helper outside the repo first.' >&2
    exit 1
fi

git bundle verify "$bundle"
mapfile -t bundle_heads < <(git bundle list-heads "$bundle")
if [[ ${#bundle_heads[@]} -ne 1 || ${bundle_heads[0]} != *' refs/heads/main' ]]; then
    echo 'Bundle must contain exactly one ref: refs/heads/main.' >&2
    exit 1
fi

git fetch --no-tags "$bundle" refs/heads/main
commit=$(git rev-parse --verify FETCH_HEAD^{commit})
parent=$(git show -s --format=%P "$commit")
if [[ $parent != "$base" ]]; then
    echo "Bundle commit must have exactly one parent, round24 ($base); got: $parent" >&2
    exit 1
fi
if [[ $(git rev-list --count "$base..$commit") != 1 ]]; then
    echo 'Bundle must contain exactly one child commit after fb4784b.' >&2
    exit 1
fi
mapfile -d '' -t all_paths < <(git diff-tree --no-commit-id --name-only -r -z "$base" "$commit")
if [[ ${#all_paths[@]} -eq 0 ]]; then
    echo 'Prepared commit has no paths.' >&2
    exit 1
fi

if [[ $mode == clean ]]; then
    # The worktree was just verified clean. Materialize the complete tree
    # (including additions/deletions) while HEAD still points at round24. Index equality
    # is checked below before the CAS update-ref; no reset is used.
    git read-tree -m -u "$base" "$commit"
else
    # The outer workspace can already contain the prepared files while HEAD is
    # still round24. Every changed/untracked path must belong to this commit.
    declare -A allowed=
    for path in "${all_paths[@]}"; do allowed["$path"]=1; done
    mapfile -d '' -t current_paths < <(
        { git diff --name-only -z HEAD; git diff --cached --name-only -z HEAD; git ls-files --others --exclude-standard -z; } | sort -zu
    )
    for path in "${current_paths[@]}"; do
        # Pre-existing Python bytecode is unrelated, never stage it.
        if [[ $path == tools/__pycache__/*.pyc ]] &&
           ! git ls-files --error-unmatch -- "$path" >/dev/null 2>&1; then
            continue
        fi
        if [[ -z ${allowed["$path"]:-} ]]; then
            echo "Unrelated worktree change: $path; no HEAD change made." >&2
            exit 1
        fi
    done
    paths=()
    for path in "${all_paths[@]}"; do
        if [[ -e $path || -L $path || $(git ls-tree "$commit" -- "$path") != *blob* ]]; then
            paths+=("$path")
        fi
    done
    if [[ ${#paths[@]} -eq 0 ]]; then
        echo 'Prepared commit adds files that are missing from this workspace.' >&2
        exit 1
    fi
    git add -A -- "${paths[@]}"
fi

git diff --cached --exit-code "$commit" --
mapfile -d '' -t remaining_untracked < <(git ls-files --others --exclude-standard -z)
for path in "${remaining_untracked[@]}"; do
    if [[ $path == tools/__pycache__/*.pyc ]]; then continue; fi
    echo 'Unexpected untracked files remain; refusing to move HEAD.' >&2
    exit 1
done
git diff --exit-code --

# CAS only: the expected base must still be HEAD. No reset, push or tag is used.
git update-ref -m 'round1: port upstream first batch (playlist resume, search source switch, startup autoplay, cover save, release notes)' HEAD "$commit" "$base"
git log -1 --format='%H %s'
git status --short
