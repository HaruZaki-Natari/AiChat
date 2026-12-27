#!/usr/bin/env bash
# Creates the GitHub Release for version.json and updates published.json (the in-app updater's feed).
set -euo pipefail
VERSION="$(python3 scripts/release_version.py name)"
TAG="v$VERSION"
APK="output/AiChat-$TAG-chroot.apk"
mv "output/AntiGem-$TAG-chroot.apk" "$APK"

tools="$(ls -d "$ANDROID_HOME"/build-tools/* | sort -V | tail -1)"
"$tools/aapt" dump badging "$APK" | grep -E "^(package|application-label:|native-code|sdkVersion)"
"$tools/apksigner" verify --print-certs "$APK" | head -3

notes="$(mktemp)"
{
  echo "## AiChat $VERSION"
  python3 -c 'import json; print("\n".join("- " + c for c in json.load(open("version.json"))["changelog"]))'
  echo
  echo "**ดาวน์โหลด:** \`$(basename "$APK")\` (มือถือ Android ชิป ARM)"
  echo
  echo "SHA-256: \`$(sha256sum "$APK" | cut -d' ' -f1)\`"
  if [[ "${SIGNING:-temporary}" != "permanent" ]]; then
    echo
    echo "> ⚠️ ไฟล์นี้เซ็นด้วยกุญแจชั่วคราว การติดตั้งรุ่นถัดไปทับจะไม่ได้ ต้องถอนแอพก่อน ดูวิธีตั้งกุญแจถาวรใน README"
  fi
  echo
  echo "Based on [AntiGem](https://github.com/antigem/antigem) by Santosh Kurmi, GPLv3."
} > "$notes"

if gh release view "$TAG" >/dev/null 2>&1; then
  gh release upload "$TAG" "$APK" --clobber
  gh release edit "$TAG" --notes-file "$notes"
else
  gh release create "$TAG" "$APK" --target "$GITHUB_SHA" --title "AiChat $VERSION" --notes-file "$notes" --latest
fi

feed="$(mktemp -d)/main"
git fetch -q origin main
git worktree add -q --detach "$feed" origin/main
python3 - "$APK" "$feed/published.json" <<'PY'
import datetime, hashlib, json, os, sys
apk, out = sys.argv[1:3]
v = json.load(open("version.json"))
blob = open(apk, "rb").read()
feed = {k: v[k] for k in ("version_code", "version_name", "changelog", "min_supported_version_code")}
feed["published_at"] = datetime.datetime.now(datetime.timezone.utc).strftime("%Y-%m-%dT%H:%M:%SZ")
feed["assets"] = {os.path.basename(apk): {"size": len(blob), "sha256": hashlib.sha256(blob).hexdigest()}}
json.dump(feed, open(out, "w"), indent=2)
PY
cd "$feed"
git add published.json
git -c user.name="github-actions[bot]" -c user.email="41898282+github-actions[bot]@users.noreply.github.com" commit -qm "Publish $TAG update feed"
git push -q origin HEAD:main
