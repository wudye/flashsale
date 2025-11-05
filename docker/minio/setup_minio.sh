#!/usr/bin/env bash
set -euo pipefail

# 简短环境变量说明（可在 docker-compose/env 中覆盖）
ENDPOINTS="${MINIO_ENDPOINTS:-http://minio:9000 http://host.docker.internal:9000 http://localhost:9000 http://127.0.0.1:9000}"
ACCESS_KEY="${MINIO_ACCESS_KEY:-admin}"
SECRET_KEY="${MINIO_SECRET_KEY:-123456789}"
BUCKET="${MINIO_BUCKET:-flashsale}"
ALIAS="${MC_ALIAS:-myminio}"
MC_BIN="${MC_BIN:-/usr/local/bin/mc}"
MAX_RETRIES="${MAX_RETRIES:-120}"
SLEEP_SEC="${SLEEP_SEC:-1}"
ALIAS_SET_RETRIES="${ALIAS_SET_RETRIES:-5}"

if [ ! -x "${MC_BIN}" ]; then
  echo "error: mc not found at ${MC_BIN}"
  exit 1
fi

echo "Will try endpoints: ${ENDPOINTS}"

for raw_ep in ${ENDPOINTS}; do
  ep="${raw_ep}"
  # 自动补全 scheme
  if [[ ! "${ep}" =~ ^https?:// ]]; then
    ep="http://${ep}"
  fi

  echo "Trying endpoint ${ep} ..."

  # 等待服务 ready（优先 /minio/health/ready）
  i=0
  while [ $i -lt $MAX_RETRIES ]; do
    if curl -sSf --connect-timeout 2 "${ep}/minio/health/ready" >/dev/null 2>&1; then
      echo "endpoint ${ep} ready (health/ready)"
      break
    fi
    if curl -sSf --connect-timeout 2 "${ep}/" >/dev/null 2>&1; then
      echo "endpoint ${ep} reachable (root)"
      break
    fi
    i=$((i+1))
    sleep ${SLEEP_SEC}
  done

  if [ $i -ge $MAX_RETRIES ]; then
    echo "endpoint ${ep} not ready after ${MAX_RETRIES} attempts, trying next endpoint..."
    continue
  fi

  # 设置 alias（重试几次）
  j=0
  until "${MC_BIN}" alias set "${ALIAS}" "${ep}" "${ACCESS_KEY}" "${SECRET_KEY}" >/dev/null 2>&1 || [ $j -ge $ALIAS_SET_RETRIES ]; do
    echo "mc alias set failed for ${ep}, retrying..."
    j=$((j+1))
    sleep 1
  done

  if [ $j -ge $ALIAS_SET_RETRIES ]; then
    echo "failed to set mc alias for ${ep}, trying next endpoint..."
    continue
  fi

  echo "mc alias set successful for ${ALIAS} -> ${ep}"

  # 判断是否为真正的 S3/MinIO server（mc admin info 成功则为 server）
  IS_S3=false
  if "${MC_BIN}" admin info "${ALIAS}" >/dev/null 2>&1; then
    IS_S3=true
    echo "detected S3/MinIO server at ${ep}"
  else
    echo "warning: ${ALIAS} does not appear to be an S3 server (mc admin info failed). Will skip S3-only operations."
  fi

  # 创建桶
  "${MC_BIN}" mb --ignore-existing "${ALIAS}/${BUCKET}" || echo "mb may have failed but continuing"

  # 应用 policy.json（仅当为 S3 且 policy 文件存在）
  if [ "${IS_S3}" = "true" ]; then
    if [ -f /docker/minio/policy.json ]; then
      echo "Applying policy file /docker/minio/policy.json to ${ALIAS}/${BUCKET} ..."
      # 尝试用 mc policy set-json（新版本），若失败再尝试 mc anonymous set-json
      if "${MC_BIN}" policy set-json /docker/minio/policy.json "${ALIAS}/${BUCKET}" >/dev/null 2>&1; then
        echo "policy set-json applied"
      else
        echo "mc policy set-json failed, trying mc anonymous set-json ..."
        if "${MC_BIN}" anonymous set-json /docker/minio/policy.json "${ALIAS}/${BUCKET}" >/dev/null 2>&1; then
          echo "anonymous set-json applied"
        else
          echo "warning: both policy set-json and anonymous set-json failed"
        fi
      fi
    else
      echo "warning: /docker/minio/policy.json not found, skipping policy application"
    fi

    # 设置匿名下载权限（S3 server 支持）
    if "${MC_BIN}" anonymous set download "${ALIAS}/${BUCKET}" >/dev/null 2>&1; then
      echo "Anonymous download access set for ${ALIAS}/${BUCKET}"
    else
      echo "warning: unable to set anonymous download for ${ALIAS}/${BUCKET}"
    fi
  else
    echo "Skipping policy and anonymous settings because ${ALIAS} is not S3-backed (likely filesystem)"
  fi

  # 列出桶验证
  if "${MC_BIN}" ls "${ALIAS}/${BUCKET}" >/dev/null 2>&1; then
    echo "Setup finished for endpoint ${ep}"
    exit 0
  else
    echo "warning: mc ls failed for ${ALIAS}/${BUCKET}, trying next endpoint..."
  fi
done

echo "All endpoints tried and setup failed"
exit 1
