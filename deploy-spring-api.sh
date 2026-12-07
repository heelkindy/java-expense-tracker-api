
#!/usr/bin/env bash

set -euo pipefail

APP_NAME="spring-api"
APP_DIR="/opt/spring-api"
RELEASE_DIR="$APP_DIR/releases"
CURRENT_LINK="$APP_DIR/current.jar"

HEALTH_CHECK="/usr/local/bin/health-check-spring-api"
LOCK_FILE="/run/lock/spring-api-deploy.lock"

log() {
    printf '[%s] %s\n' \
        "$(date '+%Y-%m-%d %H:%M:%S')" "$*"
}

die() {
    log "ERROR: $*" >&2
    exit 1
}

# 1. Validate execution
[[ "$EUID" -eq 0 ]] || die "Run with sudo"

[[ $# -eq 1 ]] || die "Usage: $0 <jar-file>"

SOURCE_JAR=$(realpath -e -- "$1") \
    || die "JAR file does not exist"

[[ -f "$SOURCE_JAR" ]] \
    || die "Invalid source file"

RELEASE_NAME=$(basename -- "$SOURCE_JAR")

[[ "$RELEASE_NAME" =~ ^[a-zA-Z0-9][a-zA-Z0-9._-]*\.jar$ ]] \
    || die "Invalid release filename"

NEW_RELEASE="$RELEASE_DIR/$RELEASE_NAME"

# 2. Acquire deployment lock
exec 9>"$LOCK_FILE"

flock -n 9 \
    || die "Another deployment is running"

log "Deployment lock acquired"

# 3. Prepare directories
install -d -o root -g root -m 755 "$RELEASE_DIR"

TEMP_DIR=$(mktemp -d "$APP_DIR/.deploy.XXXXXX")

trap 'rm -rf -- "$TEMP_DIR"' EXIT

# 4. Save current release
[[ -L "$CURRENT_LINK" ]] \
    || die "current.jar must be a symbolic link"

PREVIOUS_RELEASE=$(readlink -f -- "$CURRENT_LINK")

[[ -f "$PREVIOUS_RELEASE" ]] \
    || die "Previous release does not exist"

[[ "$PREVIOUS_RELEASE" == "$RELEASE_DIR/"* ]] \
    || die "Previous release is outside releases"

log "Current release: $PREVIOUS_RELEASE"

# 5. Check baseline health
log "Checking current application health"

"$HEALTH_CHECK" 3 \
    || die "Current application is unhealthy"

# 6. Stage and validate artifact
STAGED_JAR="$TEMP_DIR/artifact.jar"

install -o root -g root -m 644 \
    "$SOURCE_JAR" "$STAGED_JAR"

log "Validating JAR artifact"

unzip -tq "$STAGED_JAR" > /dev/null \
    || die "Corrupted JAR artifact"

unzip -p "$STAGED_JAR" META-INF/MANIFEST.MF \
    > "$TEMP_DIR/manifest"

grep -q '^Main-Class:' "$TEMP_DIR/manifest" \
    || die "JAR has no Main-Class"

# 7. Install immutable release
if [[ -e "$NEW_RELEASE" || -L "$NEW_RELEASE" ]]; then

    [[ -f "$NEW_RELEASE" && ! -L "$NEW_RELEASE" ]] \
        || die "Invalid existing release"

    cmp -s "$STAGED_JAR" "$NEW_RELEASE" \
        || die "Release name already exists with different content"

    log "Release already exists, reusing it"

else

    mv -T -- "$STAGED_JAR" "$NEW_RELEASE"
    log "Release installed: $NEW_RELEASE"

fi

if [[ "$NEW_RELEASE" == "$PREVIOUS_RELEASE" ]]; then
    log "Release is already active. Nothing to deploy"
    exit 0
fi

# 8. Atomic symlink switch
switch_release() {
    local target="$1"
    local temp_link="$TEMP_DIR/current.jar"

    rm -f -- "$temp_link"

    ln -s -- "$target" "$temp_link" &&
        mv -Tf -- "$temp_link" "$CURRENT_LINK"
}

# 9. Restart and verify
restart_and_verify() {

    systemctl restart "$APP_NAME" 9>&- \
        || return 1

    "$HEALTH_CHECK" 9>&- \
        || return 1

    systemctl is-active --quiet "$APP_NAME"
}

# 10. Automatic rollback
rollback() {

    log "Rolling back to: $PREVIOUS_RELEASE"

    if switch_release "$PREVIOUS_RELEASE" \
        && restart_and_verify; then

        log "Rollback successful"
        exit 1

    fi

    log "CRITICAL: Rollback failed" >&2
    exit 2
}

# 11. Activate new release
log "Activating release: $NEW_RELEASE"

switch_release "$NEW_RELEASE" \
    || die "Cannot switch release"

# 12. Restart and perform health check
log "Restarting application"

if restart_and_verify; then

    log "Deployment successful"
    log "Active release: $NEW_RELEASE"
    exit 0

else

    log "Deployment failed"

    journalctl -u "$APP_NAME" \
        -n 30 --no-pager || true

    rollback

fi
