#!/bin/bash
# 停止脚本：取消后台启动的Java应用
# 用法：./stop.sh

APP_NAME="application-1.0.jar"
PID_FILE="app.pid"

# 优先使用PID文件停止
if [ -f "$PID_FILE" ]; then
    PID=$(cat "$PID_FILE")
    if ps -p "$PID" > /dev/null 2>&1; then
        echo "正在停止应用，PID: $PID ..."
        kill "$PID"

        # 等待最多10秒，看进程是否正常退出
        for i in {1..10}; do
            if ! ps -p "$PID" > /dev/null 2>&1; then
                echo "应用已正常停止"
                rm -f "$PID_FILE"
                exit 0
            fi
            sleep 1
        done

        # 如果还没退出，强制杀死
        echo "正常停止超时，强制结束进程..."
        kill -9 "$PID"
        sleep 1
        if ps -p "$PID" > /dev/null 2>&1; then
            echo "强制结束失败，请手动检查"
            exit 1
        else
            echo "应用已强制停止"
            rm -f "$PID_FILE"
            exit 0
        fi
    else
        echo "PID文件中的进程不存在，清理PID文件"
        rm -f "$PID_FILE"
    fi
fi

# 如果PID文件不存在，通过jar名查找进程
echo "未找到PID文件，尝试通过应用名查找进程..."
PIDS=$(pgrep -f "java -jar.*$APP_NAME")

if [ -z "$PIDS" ]; then
    echo "没有找到正在运行的应用"
    exit 0
fi

for PID in $PIDS; do
    echo "正在停止进程 PID: $PID ..."
    kill "$PID"
done

# 等待进程退出
sleep 2

# 检查是否还有残留
PIDS=$(pgrep -f "java -jar.*$APP_NAME")
if [ -n "$PIDS" ]; then
    echo "强制停止残留进程..."
    for PID in $PIDS; do
        kill -9 "$PID"
    done
    sleep 1
fi

echo "应用已停止"