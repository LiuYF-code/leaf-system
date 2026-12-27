#!/bin/bash
# 启动脚本：后台启动Java应用
# 用法：./start.sh

APP_NAME="application-1.0.jar"
LOG_FILE="./resources/log/app/springboot-start.log"
PID_FILE="app.pid"

# 检查jar文件是否存在
if [ ! -f "$APP_NAME" ]; then
    echo "错误：找不到 $APP_NAME 文件"
    exit 1
fi

# 检查应用是否已经在运行
if [ -f "$PID_FILE" ]; then
    OLD_PID=$(cat "$PID_FILE")
    if ps -p "$OLD_PID" > /dev/null 2>&1; then
        echo "应用已经在运行中，PID: $OLD_PID"
        exit 1
    else
        echo "发现残留的PID文件，清理后继续..."
        rm -f "$PID_FILE"
    fi
fi

# 后台启动应用
echo "正在启动 $APP_NAME ..."
nohup java -jar "$APP_NAME" > "$LOG_FILE" 2>&1 &
NEW_PID=$!

# 保存PID到文件
echo "$NEW_PID" > "$PID_FILE"

# 等待1秒检查进程是否启动成功
sleep 1
if ps -p "$NEW_PID" > /dev/null 2>&1; then
    echo "启动成功！PID: $NEW_PID"
    echo "日志文件: $LOG_FILE"
else
    echo "启动失败！请查看日志文件: $LOG_FILE"
    exit 1
fi