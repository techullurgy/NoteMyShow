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

# Runs an Android CLI command in a build dir, retrying transient failures (such as a Gradle
# plugin that momentarily fails to resolve). Leaves the JSON result in $WORK/<name>.json.
cli_json() {
  local name="$1" dir="$2"; shift 2
  local attempt
  for attempt in 1 2 3; do
    (cd "$dir" && android "$@") > "$WORK/$name.raw" 2> "$WORK/$name.err" || true
    # The CLI may print progress lines before the JSON document.
    sed -n '/^{/,$p' "$WORK/$name.raw" > "$WORK/$name.json"
    jq -e '.success' "$WORK/$name.json" > /dev/null 2>&1 && return 0
    (( attempt < 3 )) && { echo "Attempt $attempt failed; retrying in $((attempt * 15))s"; sleep $((attempt * 15)); }
  done
  cat "$WORK/$name.raw" "$WORK/$name.err" >&2
  return 1
}

echo '[]' > "$WORK/manifest.json"
total=0
failed=0
modules=0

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
    modules=$((modules + 1))
    echo "::group::Previews of $gradle_path in $rel_build"

    # List previews of the module and of the workspace modules it depends on (--all).
    if ! cli_json list "$build" preview list --all --format=json "?$gradle_path"; then
      echo "::error title=Preview listing failed::$gradle_path in $rel_build"
      failed=$((failed + 1))
      echo "::endgroup::"
      continue
    fi
    # A function with several @Preview annotations is listed once per annotation: render it once.
    mapfile -t FQNS < <(jq -r '[.previews[].methodFqn] | unique[]' "$WORK/list.json")
    echo "Found ${#FQNS[@]} preview(s)"

    results='[]'
    if (( ${#FQNS[@]} > 0 )); then
      args=()
      for fqn in "${FQNS[@]}"; do args+=("--fqn=$fqn"); done
      mkdir -p "$dest"
      if cli_json render "$build" preview render --format=json --output="$dest" "${args[@]}" "?$gradle_path"; then
        # Store image paths relative to the archive root.
        results="$(jq --arg root "$OUT/" '[.results[] | .imagePath |= (if . then ltrimstr($root) else . end)]' "$WORK/render.json")"
      else
        echo "::error title=Preview rendering failed::$gradle_path in $rel_build"
        failed=$((failed + 1))
      fi
    fi

    # Through files, not arguments: hundreds of images overflow the command line.
    printf '%s' "$results" > "$WORK/results.json"
    count="$(jq 'length' "$WORK/results.json")"
    total=$((total + count))
    jq --arg build "$rel_build" --arg module "$gradle_path" --argjson listed "${#FQNS[@]}" --slurpfile results "$WORK/results.json" \
      '. + [{build: $build, module: $module, listed: $listed, rendered: ($results[0] | length), previews: $results[0]}]' \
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
    # One line per preview function (a parameterised preview renders one image per state and
    # adaptive case), so the notes stay far below GitHub's release-body limit.
    echo "<details><summary>Rendered previews</summary>"
    echo
    echo "| Preview | Images |"
    echo "|---|---:|"
    jq -r '.[] | .module as $m | .previews | group_by(.methodFqn)[] | "| `\($m)` `\(.[0].methodFqn)` | \(length) |"' "$OUT/previews.json"
    echo
    echo "</details>"
  else
    echo "_No \`@Preview\` functions were found._"
  fi
} > "$OUT/SUMMARY.md"

echo "Rendered $total preview(s); $failed module step(s) failed."
(( modules > 0 )) || { echo "::error::No Android application modules found"; exit 1; }
(( failed == 0 ))
