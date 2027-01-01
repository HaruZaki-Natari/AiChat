#!/usr/bin/env bash
# Creates the GitHub Release for version.json and updates published.json (the in-app updater's feed).
set -euo pipefail
VERSION="$(python3 scripts/release_version.py name)"
TAG="v$VERSION"
APK="output/AiChat-$TAG-chroot.apk"
mv "output/AntiGem-$TAG-chroot.apk" "$APK"

tools="$(ls -d "$ANDROID_HOME"/build-tools/* | sort -V | tail -1)"
badging="$("$tools/aapt" dump badging "$APK")"
code="$(python3 scripts/release_version.py code)"
grep -Fq "package: name='ai.aichats' versionCode='$code' versionName='$VERSION'" <<< "$badging" || exit 1
grep -Fxq "application-label:'Crimson'" <<< "$badging" || exit 1
grep -E "^(package|application-label:|native-code|sdkVersion)" <<< "$badging"
certs="$("$tools/apksigner" verify --print-certs "$APK")"
expected='bae2df8aa967c999634a8f676f021f10de276d35209e672c4453d2a7375b6831'
grep -F "certificate SHA-256 digest: $expected" <<< "$certs" || { echo 'Not the original AiChat release signer'; exit 1; }
previous="$(python3 -c 'import json; print(json.load(open("published.json"))["version_code"])')"
(( code > previous )) || { echo "Build $code must be newer than $previous"; exit 1; }

notes="$(mktemp)"
{
  echo "## Crimson $VERSION"
  python3 -c 'import json; print("\n".join("- " + c for c in json.load(open("version.json"))["changelog"]))'
  echo
  echo "**ดาวน์โหลด:** \`$(basename "$APK")\` (มือถือ Android ชิป ARM)"
  echo
  echo "SHA-256: \`$(sha256sum "$APK" | cut -d' ' -f1)\`"
  echo
  echo 'อัปเดตจาก AiChat ได้โดยไม่ต้องถอนแอป แนะนำให้สำรองแชตก่อน หาก Android แจ้งลายเซ็นไม่ตรง ให้หยุดและเก็บแอปเดิมไว้'
  echo
  echo "Based on [AntiGem](https://github.com/antigem/antigem) by Santosh Kurmi, GPLv3."
} > "$notes"

if draft="$(gh release view "$TAG" --json isDraft --jq '.isDraft')"; then
  [[ "$draft" == true ]] || { echo "Refusing to replace $TAG"; exit 1; }
  gh release upload "$TAG" "$APK"
  gh release edit "$TAG" --target "$GITHUB_SHA" --title "Crimson $VERSION" --notes-file "$notes" --draft=false --latest
else
  gh release create "$TAG" "$APK" --target "$GITHUB_SHA" --title "Crimson $VERSION" --notes-file "$notes" --latest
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
