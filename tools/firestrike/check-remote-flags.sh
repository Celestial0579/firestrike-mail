#!/bin/sh
# SPDX-License-Identifier: Apache-2.0
# Firestrike Mail must not fetch feature flags from upstream servers. Upstream turned the remote
# catalog off by removing it from the provider list of the feature flag evaluator (upstream #12168).
# This check fails if a rebase brings the remote provider back into that list, or if the list moved
# so the check cannot find it any more. Also checks that both build types bind the Firestrike provider.
# Usage: tools/firestrike/check-remote-flags.sh
set -eu

root=$(cd "$(dirname "$0")/../.." && pwd)
module=$root/core/featureflag/src/commonMain/kotlin/net/thunderbird/core/featureflag/inject/FeatureFlagModule.kt
status=0

if [ ! -f "$module" ]; then
    echo "remote flags: $module not found, check the feature flag wiring by hand" >&2
    exit 1
fi

# The evaluator's provider list: from "DefaultMultiFeatureFlagProviderEvaluator(" to its "logger = get(),".
block=$(awk '/DefaultMultiFeatureFlagProviderEvaluator\(/ { on = 1 } on { print } on && /logger = get\(\),/ { exit }' "$module")
if [ -z "$block" ] || ! printf '%s\n' "$block" | grep -q 'providers = buildList'; then
    echo "remote flags: evaluator provider list not found in FeatureFlagModule.kt, check by hand" >&2
    status=1
elif printf '%s\n' "$block" | grep -Eq 'InjectQualifier\.Remote|RemoteCatalogFeatureFlagProvider'; then
    echo "remote flags: the remote catalog is back in the evaluator provider list:" >&2
    printf '%s\n' "$block" >&2
    status=1
fi

for config in \
    app-firestrike/src/debug/kotlin/io/github/celestial0579/firestrikemail/dev/DebugConfig.kt \
    app-firestrike/src/release/kotlin/io/github/celestial0579/firestrikemail/dev/ReleaseConfig.kt; do
    if ! grep -q 'FirestrikeFeatureFlagProvider(' "$root/$config"; then
        echo "remote flags: $config does not bind FirestrikeFeatureFlagProvider" >&2
        status=1
    fi
done

if [ "$status" -eq 0 ]; then
    echo "remote flags: OK (remote catalog not used, Firestrike provider bound)"
fi
exit "$status"
