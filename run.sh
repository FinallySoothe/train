#!/bin/bash
# 健身打卡后端启停脚本
# 用法: sh run.sh start | stop | restart | status

APP_NAME="fitness-backend-1.0.0.jar"
# 脚本所在目录作为工作目录，jar 与脚本放同一目录
APP_DIR=$(cd "$(dirname "$0")" && pwd)
JAR_PATH="$APP_DIR/$APP_NAME"
LOG_FILE="$APP_DIR/app.log"
PID_FILE="$APP_DIR/app.pid"
JAVA_OPTS="-Xms256m -Xmx512m"

get_pid() {
    if [ -f "$PID_FILE" ]; then
        cat "$PID_FILE"
    else
        pgrep -f "java.*$APP_NAME" | head -1
    fi
}

is_running() {
    PID=$(get_pid)
    [ -n "$PID" ] && kill -0 "$PID" 2>/dev/null
}

start() {
    if is_running; then
        echo "已在运行中 (PID: $(get_pid))，无需重复启动"
        return 0
    fi
    if [ ! -f "$JAR_PATH" ]; then
        echo "找不到 $JAR_PATH，请确认 jar 和脚本在同一目录"
        return 1
    fi
    echo "启动 $APP_NAME ..."
    nohup java $JAVA_OPTS -jar "$JAR_PATH" >> "$LOG_FILE" 2>&1 &
    echo $! > "$PID_FILE"

    # 最多等 30 秒确认启动成功
    for i in $(seq 1 30); do
        if curl -s -m 2 "http://localhost:8081/api/dashboard" >/dev/null 2>&1; then
            echo "启动成功 (PID: $(cat $PID_FILE))，日志: $LOG_FILE"
            return 0
        fi
        if ! is_running; then
            echo "进程已退出，启动失败，最近日志如下："
            tail -20 "$LOG_FILE"
            rm -f "$PID_FILE"
            return 1
        fi
        sleep 1
    done
    echo "进程在跑 (PID: $(cat $PID_FILE)) 但接口 30 秒内未就绪，请检查日志: $LOG_FILE"
    return 1
}

stop() {
    if ! is_running; then
        echo "未在运行，无需停止"
        rm -f "$PID_FILE"
        return 0
    fi
    PID=$(get_pid)
    echo "停止 $APP_NAME (PID: $PID) ..."
    kill "$PID"
    # 最多等 15 秒优雅退出，超时强杀
    for i in $(seq 1 15); do
        if ! kill -0 "$PID" 2>/dev/null; then
            rm -f "$PID_FILE"
            echo "已停止"
            return 0
        fi
        sleep 1
    done
    echo "优雅停止超时，强制结束"
    kill -9 "$PID" 2>/dev/null
    rm -f "$PID_FILE"
    echo "已停止"
}

status() {
    if is_running; then
        echo "运行中 (PID: $(get_pid))"
        curl -s -m 3 "http://localhost:8081/api/dashboard" >/dev/null 2>&1 \
            && echo "接口检查: 正常" || echo "接口检查: 无响应，请看日志 $LOG_FILE"
    else
        echo "未运行"
    fi
}

case "$1" in
    start)   start ;;
    stop)    stop ;;
    restart) stop; start ;;
    status)  status ;;
    *)       echo "用法: sh run.sh {start|stop|restart|status}"; exit 1 ;;
esac
