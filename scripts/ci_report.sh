#!/usr/bin/env bash
# Puts the build's state and the end of its log on the ci-logs branch, so it can be read without opening Actions.
set -euo pipefail
dir="$(mktemp -d)"
{
  echo "status=$1"
  echo "run=${GITHUB_SERVER_URL}/${GITHUB_REPOSITORY}/actions/runs/${GITHUB_RUN_ID}"
  echo "commit=${GITHUB_SHA}"
  echo "time=$(date -u +%FT%TZ)"
} > "$dir/status.txt"
[[ -f build.log ]] && tail -c 400000 build.log > "$dir/build.log"
cd "$dir"
git init -q -b ci-logs
git add .
git -c user.name="github-actions[bot]" -c user.email="41898282+github-actions[bot]@users.noreply.github.com" commit -qm "Build $1"
git push -qf "https://x-access-token:${GH_TOKEN}@github.com/${GITHUB_REPOSITORY}.git" ci-logs
