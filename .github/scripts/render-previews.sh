#!/usr/bin/env bash
# Renders every Compose @Preview of every Android application module in every Gradle build of the
# repository with the Android CLI (`android preview list` + `android preview render`).
#
# Usage: render-previews.sh <output-dir>
# Output: <output-dir>/<gradle-build>/<module>/... PNGs, plus <output-dir>/previews.json (manifest)
# and <output-dir>/SUMMARY.md (used as the release description).
set -euo pipefail

OUT="$(realpath -m "${1:?usage: render-previews.sh <output-dir>}")"
REPO="$(git rev-parse --show-toplevel)"
mkdir -p "$OUT"
WORK="$(mktemp -d)"
trap 'rm -rf "$WORK"' EXIT

# A module is an Android application if its build script applies the plugin (not "apply false").
is_android_app() {
  grep -E 'com\.android\.application|plugins\.android[A-Za-z]*[Aa]pplication' "$1" | grep -vq 'apply[[:space:]]*false'
}

# Every directory holding a settings script is a Gradle build (root project).
mapfile -t BUILDS < <(find "$REPO" \( -name build -o -name .gradle -o -name node_modules \) -prune -o \
  \( -name settings.gradle.kts -o -name settings.gradle \) -print | xargs -r -n1 dirname | sort -u)

echo '[]' > "$WORK/manifest.json"
total=0
failed=0

for build in "${BUILDS[@]}"; do
  rel_build="$(realpath --relative-to="$REPO" "$build")"
  mapfile -t SCRIPTS < <(find "$build" -mindepth 2 \( -name build -o -name .gradle \) -prune -o \
    \( -name build.gradle.kts -o -name build.gradle \) -print | sort)
  for script in "${SCRIPTS[@]}"; do
    is_android_app "$script" || continue
    module_dir="$(dirname "$script")"
    rel_module="$(realpath --relative-to="$build" "$module_dir")"
    gradle_path=":${rel_module//\//:}"
    dest="$OUT/$rel_build/$rel_module"
    echo "::group::Previews of $gradle_path in $rel_build"

    # List previews of the module and of the workspace modules it depends on (--all).
    (cd "$build" && android preview list --all --format=json "?$gradle_path") > "$WORK/list.raw" 2> "$WORK/list.err" || true
    if ! sed -n '/^{/,$p' "$WORK/list.raw" > "$WORK/list.json" || ! jq -e '.success' "$WORK/list.json" > /dev/null 2>&1; then
      echo "::error title=Preview listing failed::$gradle_path in $rel_build"
      cat "$WORK/list.raw" "$WORK/list.err" >&2
      failed=$((failed + 1))
      echo "::endgroup::"
      continue
    fi
    mapfile -t FQNS < <(jq -r '.previews[].methodFqn' "$WORK/list.json")
    echo "Found ${#FQNS[@]} preview(s)"

    results='[]'
    if (( ${#FQNS[@]} > 0 )); then
      args=()
      for fqn in "${FQNS[@]}"; do args+=("--fqn=$fqn"); done
      mkdir -p "$dest"
      (cd "$build" && android preview render --format=json --output="$dest" "${args[@]}" "?$gradle_path") \
        > "$WORK/render.raw" 2> "$WORK/render.err" || true
      if sed -n '/^{/,$p' "$WORK/render.raw" > "$WORK/render.json" && jq -e '.success' "$WORK/render.json" > /dev/null 2>&1; then
        # Store image paths relative to the archive root.
        results="$(jq --arg root "$OUT/" '[.results[] | .imagePath |= (if . then ltrimstr($root) else . end)]' "$WORK/render.json")"
      else
        echo "::error title=Preview rendering failed::$gradle_path in $rel_build"
        cat "$WORK/render.raw" "$WORK/render.err" >&2
        failed=$((failed + 1))
      fi
    fi

    count="$(jq 'length' <<< "$results")"
    total=$((total + count))
    jq --arg build "$rel_build" --arg module "$gradle_path" --argjson listed "${#FQNS[@]}" --argjson results "$results" \
      '. + [{build: $build, module: $module, listed: $listed, rendered: ($results | length), previews: $results}]' \
      "$WORK/manifest.json" > "$WORK/next.json" && mv "$WORK/next.json" "$WORK/manifest.json"
    echo "::endgroup::"
  done
done

cp "$WORK/manifest.json" "$OUT/previews.json"

{
  echo "| Gradle build | Module | Listed | Rendered |"
  echo "|---|---|---:|---:|"
  jq -r '.[] | "| `\(.build)` | `\(.module)` | \(.listed) | \(.rendered) |"' "$OUT/previews.json"
  echo
  if (( total > 0 )); then
    echo "<details><summary>Rendered previews</summary>"
    echo
    jq -r '.[] | .module as $m | .previews[] | "- `\($m)` `\(.methodFqn)` → `\(.imagePath)`"' "$OUT/previews.json"
    echo
    echo "</details>"
  else
    echo "_No \`@Preview\` functions were found._"
  fi
} > "$OUT/SUMMARY.md"

echo "Rendered $total preview(s); $failed module step(s) failed."
(( $(jq 'length' "$OUT/previews.json") > 0 )) || { echo "::error::No Android application modules found"; exit 1; }
(( failed == 0 ))
