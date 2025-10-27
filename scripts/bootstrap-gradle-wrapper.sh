#!/usr/bin/env bash
set -euo pipefail
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
REPO_ROOT="$(cd "${SCRIPT_DIR}/.." && pwd)"
WRAPPER_JAR="${REPO_ROOT}/gradle/wrapper/gradle-wrapper.jar"
PROPERTIES_FILE="${REPO_ROOT}/gradle/wrapper/gradle-wrapper.properties"

if [[ -f "${WRAPPER_JAR}" ]]; then
  exit 0
fi

if [[ ! -f "${PROPERTIES_FILE}" ]]; then
  echo "Gradle wrapper properties not found at ${PROPERTIES_FILE}" >&2
  exit 1
fi

mkdir -p "$(dirname "${WRAPPER_JAR}")"

DISTRIBUTION_URL=$(grep -E '^distributionUrl=' "${PROPERTIES_FILE}" | cut -d'=' -f2-)
if [[ -z "${DISTRIBUTION_URL}" ]]; then
  echo "Unable to determine distributionUrl from ${PROPERTIES_FILE}" >&2
  exit 1
fi
DISTRIBUTION_URL=${DISTRIBUTION_URL//\\/}

TMP_DIR=$(mktemp -d)
cleanup() {
  rm -rf "${TMP_DIR}"
}
trap cleanup EXIT

ARCHIVE="${TMP_DIR}/gradle-distribution.zip"

if command -v curl >/dev/null 2>&1; then
  curl -sSL "${DISTRIBUTION_URL}" -o "${ARCHIVE}"
elif command -v wget >/dev/null 2>&1; then
  wget -q "${DISTRIBUTION_URL}" -O "${ARCHIVE}"
else
  echo "Either curl or wget is required to download the Gradle distribution." >&2
  exit 1
fi

if [[ ! -s "${ARCHIVE}" ]]; then
  echo "Failed to download Gradle distribution from ${DISTRIBUTION_URL}" >&2
  exit 1
fi

if ! command -v unzip >/dev/null 2>&1; then
  echo "The 'unzip' command is required to extract the Gradle wrapper." >&2
  exit 1
fi

# Extract the wrapper JAR from the distribution archive
if ! unzip -p "${ARCHIVE}" "gradle-*/lib/gradle-wrapper.jar" > "${WRAPPER_JAR}"; then
  echo "gradle-wrapper.jar not found inside the downloaded distribution." >&2
  exit 1
fi

