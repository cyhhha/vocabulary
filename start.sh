#!/usr/bin/env bash

set -euo pipefail

PROJECT_ROOT="$(cd "$(dirname "$0")" && pwd)"
SERVER_JAR="${PROJECT_ROOT}/vocabulary-server/target/vocabulary-server-1.0.0-SNAPSHOT.jar"
WEB_ROOT="${PROJECT_ROOT}/vocabulary-web"

# Homebrew 的 node@22 默认不会加入 PATH。
if ! command -v node >/dev/null 2>&1; then
  for node_bin in /opt/homebrew/opt/node@22/bin /usr/local/opt/node@22/bin; do
    if [[ -x "${node_bin}/node" ]]; then
      export PATH="${node_bin}:${PATH}"
      break
    fi
  done
fi

package_manager=""
if command -v node >/dev/null 2>&1 \
  && command -v npm >/dev/null 2>&1; then
  package_manager="$(command -v npm)"
elif command -v node >/dev/null 2>&1 \
  && command -v pnpm >/dev/null 2>&1; then
  package_manager="$(command -v pnpm)"
else
  codex_node_bin="${HOME}/.cache/codex-runtimes/codex-primary-runtime/dependencies/node/bin"
  codex_pnpm="${HOME}/.cache/codex-runtimes/codex-primary-runtime/dependencies/bin/fallback/pnpm"
  if [[ -x "${codex_node_bin}/node" ]] && [[ -x "${codex_pnpm}" ]]; then
    export PATH="${codex_node_bin}:${PATH}"
    package_manager="${codex_pnpm}"
  fi
fi

backend_pid=""
frontend_pid=""

cleanup() {
  trap - EXIT INT TERM

  if [[ -n "${frontend_pid}" ]] && kill -0 "${frontend_pid}" 2>/dev/null; then
    kill "${frontend_pid}"
  fi
  if [[ -n "${backend_pid}" ]] && kill -0 "${backend_pid}" 2>/dev/null; then
    kill "${backend_pid}"
  fi

  wait 2>/dev/null || true
}

check_command() {
  if ! command -v "$1" >/dev/null 2>&1; then
    echo "缺少命令：$1"
    exit 1
  fi
}

stop_existing_backend() {
  local existing_pids
  local existing_pid
  local existing_command

  existing_pids="$(lsof -nP -iTCP:8080 -sTCP:LISTEN -t 2>/dev/null || true)"
  if [[ -z "${existing_pids}" ]]; then
    return
  fi

  for existing_pid in ${existing_pids}; do
    existing_command="$(ps -p "${existing_pid}" -o command=)"
    if [[ "${existing_command}" == *"vocabulary-server-1.0.0-SNAPSHOT.jar"* ]]; then
      echo "正在关闭遗留的后端进程（PID ${existing_pid}）..."
      kill "${existing_pid}"

      for _ in {1..10}; do
        if ! kill -0 "${existing_pid}" 2>/dev/null; then
          break
        fi
        sleep 1
      done
    else
      echo "8080 端口已被其他程序占用："
      echo "${existing_command}"
      exit 1
    fi
  done
}

trap cleanup EXIT INT TERM

check_command java
check_command mvn
check_command node
check_command curl
check_command lsof

if [[ -z "${package_manager}" ]]; then
  echo "缺少 npm 或 pnpm。"
  exit 1
fi

stop_existing_backend

echo "正在构建后端..."
cd "${PROJECT_ROOT}"
mvn -pl vocabulary-server -am package -DskipTests

echo "正在启动后端..."
java -jar "${SERVER_JAR}" &
backend_pid=$!

echo "正在等待后端就绪..."
backend_ready=false
for _ in {1..30}; do
  if curl --silent --fail \
    "http://localhost:8080/api/v1/vocabulary-types" >/dev/null; then
    backend_ready=true
    break
  fi

  if ! kill -0 "${backend_pid}" 2>/dev/null; then
    echo "后端启动失败，请查看上面的日志。"
    exit 1
  fi
  sleep 1
done

if [[ "${backend_ready}" != "true" ]]; then
  echo "后端启动超时。"
  exit 1
fi

cd "${WEB_ROOT}"
if [[ ! -d node_modules ]]; then
  echo "正在安装前端依赖..."
  "${package_manager}" install
fi

echo "正在启动前端..."
"${package_manager}" run dev &
frontend_pid=$!

echo
echo "启动完成："
echo "前端：http://localhost:3000"
echo "后端：http://localhost:8080"
echo "按 Ctrl+C 同时停止前后端。"

while kill -0 "${backend_pid}" 2>/dev/null \
  && kill -0 "${frontend_pid}" 2>/dev/null; do
  sleep 1
done

echo "服务已停止，请查看上面的日志。"
exit 1
