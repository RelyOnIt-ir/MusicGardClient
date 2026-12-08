#!/usr/bin/env bash
# Fetch the latest remote changes, switch to the dev branch, fast-forward it,
# and update all git submodules.
#
# Usage:
#   scripts/sync-dev.sh            # submodules follow commits recorded in dev
#   scripts/sync-dev.sh --remote   # submodules follow their remote branch tips
#
# Environment overrides:
#   BRANCH=dev REMOTE=origin scripts/sync-dev.sh

set -euo pipefail

BRANCH="${BRANCH:-dev}"
REMOTE="${REMOTE:-origin}"
SUBMODULE_REMOTE=false

for arg in "$@"; do
  case "$arg" in
    --remote) SUBMODULE_REMOTE=true ;;
    -h|--help)
      sed -n '2,10p' "$0" | sed 's/^# \{0,1\}//'
      exit 0
      ;;
    *)
      echo "Unknown option: $arg" >&2
      exit 1
      ;;
  esac
done

cd "$(git rev-parse --show-toplevel)"

if ! git diff --quiet || ! git diff --cached --quiet; then
  echo "Working tree has uncommitted changes. Commit or stash them first." >&2
  exit 1
fi

echo "Fetching $REMOTE..."
git fetch "$REMOTE" --prune --tags

if git show-ref --verify --quiet "refs/heads/$BRANCH"; then
  git checkout "$BRANCH"
else
  git checkout -b "$BRANCH" --track "$REMOTE/$BRANCH"
fi

echo "Fast-forwarding $BRANCH from $REMOTE/$BRANCH..."
git merge --ff-only "$REMOTE/$BRANCH"

echo "Syncing submodule URLs..."
git submodule sync --recursive

echo "Initializing submodules at the commits recorded in $BRANCH..."
git submodule update --init --recursive

echo "Fetching submodules..."
git submodule foreach --recursive 'git fetch --all --prune'

if [[ "$SUBMODULE_REMOTE" == true ]]; then
  echo "Updating submodules to their remote branch tips..."
  git submodule update --recursive --remote
fi

echo "Done. On branch $(git branch --show-current)."
git submodule status --recursive
