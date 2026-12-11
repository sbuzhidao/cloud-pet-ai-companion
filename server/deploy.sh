#!/usr/bin/env bash
set -euo pipefail

APP_DIR=/opt/yunpet
SRC_DIR="$(cd "$(dirname "$0")" && pwd)"
NODE_BIN="$(command -v node || true)"

if [ -z "$NODE_BIN" ]; then
  echo "node not found. install Node 20 first."
  exit 1
fi

echo "node: $NODE_BIN ($("$NODE_BIN" -v))"

if [ "$SRC_DIR" != "$APP_DIR" ]; then
  mkdir -p "$APP_DIR"
  cp -r "$SRC_DIR"/. "$APP_DIR"/
fi

cd "$APP_DIR"
rm -rf node_modules
npm install --omit=dev

mkdir -p data public

if [ ! -f .env ]; then
  cat > .env <<EOF
PORT=8080
DB_PATH=$APP_DIR/data/pet.db
OWNER_TOKEN=$(openssl rand -hex 24)
KEEPER_TOKEN=$(openssl rand -hex 24)
ALLOW_RESET=1
EOF
fi

cat > /etc/systemd/system/yunpet.service <<EOF
[Unit]
Description=YunPet API
After=network.target

[Service]
Type=simple
WorkingDirectory=$APP_DIR
EnvironmentFile=$APP_DIR/.env
ExecStart=$NODE_BIN $APP_DIR/src/index.js
Restart=always
RestartSec=3

[Install]
WantedBy=multi-user.target
EOF

systemctl daemon-reload
systemctl enable yunpet
systemctl restart yunpet
sleep 1
systemctl --no-pager --full status yunpet || true

echo
echo "===== tokens (save these) ====="
grep -E '^(OWNER|KEEPER)_TOKEN=' "$APP_DIR/.env"
echo "==============================="
echo
echo "test: curl http://127.0.0.1:8080/health"
