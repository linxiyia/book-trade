#!/bin/bash
# ==============================================
# Campus Book Trade - Deployment Script
# Run this on the Baota server via Terminal
# ==============================================
set -e

APP_DIR="/www/wwwroot/booktrade"
BACKEND_PORT=8080

echo "=========================================="
echo " Campus Book Trade Deployment"
echo "=========================================="

# 1. Create directories
echo "[1/5] Creating directories..."
mkdir -p $APP_DIR/frontend
mkdir -p $APP_DIR/backend
mkdir -p $APP_DIR/backend/uploads/covers

# 2. Import database (if schema.sql is present)
if [ -f "$APP_DIR/schema.sql" ]; then
    echo "[2/5] Importing database schema..."
    mysql -uroot -proot < $APP_DIR/schema.sql 2>/dev/null || echo "  Database may already exist, continuing..."
else
    echo "[2/5] Skipping database (schema.sql not found)"
fi

# 3. Setup Nginx config
echo "[3/5] Configuring Nginx..."
if [ -f "$APP_DIR/booktrade.conf" ]; then
    cp $APP_DIR/booktrade.conf /www/server/panel/vhost/nginx/booktrade.conf
    # Reload nginx
    nginx -s reload 2>/dev/null || /etc/init.d/nginx reload 2>/dev/null || echo "  Please reload Nginx manually from Baota panel"
    echo "  Nginx configured"
else
    echo "  Nginx config not found, skipping"
fi

# 4. Stop existing backend
echo "[4/5] Stopping existing backend process..."
pkill -f "book-trade-1.0.0.jar" 2>/dev/null || true
sleep 2

# 5. Start backend
echo "[5/5] Starting Spring Boot backend..."
cd $APP_DIR/backend
nohup java -jar book-trade-1.0.0.jar --spring.profiles.active=dev \
    --server.port=$BACKEND_PORT \
    --upload.path=$APP_DIR/backend/uploads \
    > $APP_DIR/backend/app.log 2>&1 &

sleep 5

# Verify
if netstat -tlnp | grep -q ":$BACKEND_PORT"; then
    echo ""
    echo "=========================================="
    echo "  Deployment Successful!"
    echo "  Website: http://120.79.23.209"
    echo "  Backend port: $BACKEND_PORT"
    echo "  Logs: $APP_DIR/backend/app.log"
    echo "=========================================="
else
    echo ""
    echo "WARNING: Backend may not have started. Check logs:"
    echo "  tail -f $APP_DIR/backend/app.log"
fi
