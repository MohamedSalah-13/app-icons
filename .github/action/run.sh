#!/usr/bin/env bash
# Runs the app-icons CLI for the GitHub Action in action.yml at the repository root.
# Every input arrives as an APP_ICONS_* environment variable and is passed to the CLI as one argument, so no value
# is ever read as shell code.
set -euo pipefail

fail() {
  echo "::error title=app-icons::$1"
  exit 1
}

# On Windows, D:/a/... rather than D:\a\...: Git Bash's tools and Java both read it.
portable() {
  if command -v cygpath > /dev/null; then
    cygpath -m "$1"
  else
    printf '%s\n' "$1"
  fi
}

args=()

# A boolean input adds its option when it is true.
flag() {
  case "$2" in
    true) args+=("--$1") ;;
    false | '') ;;
    *) fail "Expected true or false for $1, not '$2'" ;;
  esac
}

# A text input adds its option and value when it is set.
value() {
  if [[ -n "$2" ]]; then
    args+=("--$1" "$2")
  fi
}

case "${APP_ICONS_MODE:-check}" in
  check) args+=(--check) ;;
  generate) ;;
  clean) args+=(--clean) ;;
  *) fail "Expected check, generate or clean for mode, not '$APP_ICONS_MODE'" ;;
esac

if [[ -n "${APP_ICONS_CONFIG:-}" ]]; then
  for setting in INPUT OUTPUT BACKGROUND_COLOR FOREGROUND MONOCHROME MANIFEST_TEMPLATE; do
    variable="APP_ICONS_$setting"
    if [[ -n "${!variable:-}" ]]; then
      fail "With config, put the generation settings in the file: remove the input $(echo "$setting" | tr 'A-Z_' 'a-z-')"
    fi
  done
  for setting in PWA ANDROID IOS PREVIEW; do
    variable="APP_ICONS_$setting"
    if [[ "${!variable:-false}" != false ]]; then
      fail "With config, put the generation settings in the file: remove the input $(echo "$setting" | tr 'A-Z' 'a-z')"
    fi
  done
  args+=(--config "$APP_ICONS_CONFIG")
else
  if [[ -z "${APP_ICONS_INPUT:-}" || -z "${APP_ICONS_OUTPUT:-}" ]]; then
    fail "Set both input and output, or config"
  fi
  flag pwa "${APP_ICONS_PWA:-false}"
  flag android "${APP_ICONS_ANDROID:-false}"
  flag ios "${APP_ICONS_IOS:-false}"
  flag preview "${APP_ICONS_PREVIEW:-false}"
  value background-color "${APP_ICONS_BACKGROUND_COLOR:-}"
  value foreground "${APP_ICONS_FOREGROUND:-}"
  value monochrome "${APP_ICONS_MONOCHROME:-}"
  value manifest-template "${APP_ICONS_MANIFEST_TEMPLATE:-}"
  args+=("$APP_ICONS_INPUT" "$APP_ICONS_OUTPUT")
fi

# The CLI needs Java 21 or newer. A JDK set up earlier in the job comes first; GitHub's runners also keep every JDK they
# ship in JAVA_HOME_<major>_<architecture>, so the job's own Java can stay older without being changed here.
java_major() {
  "$1" -version 2>&1 | sed -n 's/.*version "\([0-9]*\).*/\1/p' | head -n 1
}
candidates=()
if [[ -n "${JAVA_HOME:-}" ]]; then
  candidates+=("$(portable "$JAVA_HOME")/bin/java")
fi
while IFS='=' read -r _ home; do
  candidates+=("$(portable "$home")/bin/java")
done < <(env | grep -E '^JAVA_HOME_[0-9]+_[A-Za-z0-9]+=' | sort -t _ -k 3,3n || true)
candidates+=(java)
java=
for candidate in "${candidates[@]}"; do
  major=$(java_major "$candidate" 2>/dev/null || true)
  if [[ -n "$major" ]] && ((major >= 21)); then
    java=$candidate
    break
  fi
done
if [[ -z "$java" ]]; then
  fail "app-icons needs Java 21 or newer. Add actions/setup-java with java-version 21 before this step."
fi

if [[ -n "${APP_ICONS_JAR:-}" ]]; then
  jar=$APP_ICONS_JAR
  if [[ ! -f "$jar" ]]; then
    fail "No app-icons jar at $jar"
  fi
else
  version=${APP_ICONS_VERSION:-}
  if [[ -z "$version" ]]; then
    # The first <version> in pom.xml is the project's: at a release tag, the release itself.
    version=$(sed -n 's:.*<version>\([^<]*\)</version>.*:\1:p' "$(portable "$APP_ICONS_ACTION_PATH")/pom.xml" | head -n 1)
  fi
  version=${version#v}
  if [[ ! "$version" =~ ^[0-9]+\.[0-9]+\.[0-9]+$ ]]; then
    fail "Expected a release version such as 0.13.0, not '$version'"
  fi
  name="app-icons-$version-cli.jar"
  folder="$(portable "$APP_ICONS_TEMP")/app-icons-$version"
  url="https://github.com/MohamedSalah-13/app-icons/releases/download/v$version/$name"
  mkdir -p "$folder"
  if ! curl -fsSL --retry 3 -o "$folder/$name" "$url" || ! curl -fsSL --retry 3 -o "$folder/$name.sha256" "$url.sha256"; then
    fail "Could not download $url. Check that v$version is released."
  fi
  # The checksum file is the one the release published beside the jar.
  if command -v sha256sum > /dev/null; then
    verified=$(cd "$folder" && sha256sum --check --strict "$name.sha256" 2>&1) || fail "Checksum mismatch: $verified"
  else
    verified=$(cd "$folder" && shasum -a 256 --check "$name.sha256" 2>&1) || fail "Checksum mismatch: $verified"
  fi
  jar=$folder/$name
fi

echo "Running ${jar##*/} with Java $(java_major "$java")"
status=0
"$java" -jar "$jar" "${args[@]}" || status=$?
if ((status == 1)) && [[ "${args[0]}" == --check ]]; then
  echo "::error title=app-icons::The icon files do not match the drawing. Generate them again and commit the result."
fi
exit "$status"
