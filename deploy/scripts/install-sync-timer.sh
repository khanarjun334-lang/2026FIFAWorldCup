#!/usr/bin/env bash
set -euo pipefail

BASE_DIR="${BASE_DIR:-/opt/worldcup}"
SYSTEMD_DIR="${BASE_DIR}/systemd"

if [[ ! -f "${SYSTEMD_DIR}/worldcup-sync.service" || ! -f "${SYSTEMD_DIR}/worldcup-sync.timer" ]]; then
  echo "missing systemd unit files under ${SYSTEMD_DIR}" >&2
  exit 1
fi

install -m 644 "${SYSTEMD_DIR}/worldcup-sync.service" /etc/systemd/system/worldcup-sync.service
install -m 644 "${SYSTEMD_DIR}/worldcup-sync.timer" /etc/systemd/system/worldcup-sync.timer

systemctl daemon-reload
systemctl enable --now worldcup-sync.timer
systemctl restart worldcup-sync.timer
systemctl status --no-pager worldcup-sync.timer
