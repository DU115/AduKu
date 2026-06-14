#!/bin/bash
# =====================================================
# 聚商盈一体化电商系统 - MySQL数据库备份脚本
# 作者: 成员A（组长/后端架构师）
# 日期: 2026-06-14
# 说明: 全量备份MySQL数据库，保留最近30天备份，支持日志记录
# 用法: 
#   手动执行: bash backup.sh
#   定时任务: crontab -e 添加以下行：
#     0 2 * * * /data/scripts/backup.sh >> /data/backup/logs/cron.log 2>&1
# =====================================================

set -euo pipefail

# ===================== 配置区域 =====================
# 数据库连接配置（可通过环境变量覆盖）
DB_HOST="${DB_HOST:-127.0.0.1}"
DB_PORT="${DB_PORT:-3306}"
DB_NAME="${DB_NAME:-union_biz}"
DB_USER="${DB_USER:-root}"
DB_PASSWORD="${DB_PASSWORD:-}"

# 备份目录配置
BACKUP_DIR="${BACKUP_DIR:-/data/backup/mysql}"
BACKUP_LOG_DIR="${BACKUP_DIR}/logs"

# 备份保留天数
RETENTION_DAYS="${RETENTION_DAYS:-30}"

# 备份文件名格式
DATE_STR=$(date +"%Y%m%d_%H%M%S")
BACKUP_FILE="${BACKUP_DIR}/${DB_NAME}_${DATE_STR}.sql.gz"
BACKUP_LOG="${BACKUP_LOG_DIR}/backup_${DATE_STR}.log"

# mysqldump额外参数
DUMP_OPTS="--single-transaction --routines --triggers --events --set-gtid-purged=OFF"
# =====================================================

# 创建备份目录
mkdir -p "${BACKUP_DIR}" "${BACKUP_LOG_DIR}"

# 日志函数
log() {
    echo "[$(date '+%Y-%m-%d %H:%M:%S')] $*" | tee -a "${BACKUP_LOG}"
}

# 错误处理
error_exit() {
    log "ERROR: $1"
    exit 1
}

log "========== MySQL数据库备份开始 =========="
log "数据库: ${DB_NAME}@${DB_HOST}:${DB_PORT}"
log "备份文件: ${BACKUP_FILE}"

# 检查mysqldump是否可用
if ! command -v mysqldump &> /dev/null; then
    error_exit "mysqldump命令不可用，请安装MySQL客户端工具"
fi

# 执行备份（使用gzip压缩）
log "正在执行mysqldump备份..."
START_TIME=$(date +%s)

if [ -z "${DB_PASSWORD}" ]; then
    mysqldump -h "${DB_HOST}" -P "${DB_PORT}" -u "${DB_USER}" \
        ${DUMP_OPTS} "${DB_NAME}" 2>>"${BACKUP_LOG}" | gzip > "${BACKUP_FILE}"
else
    mysqldump -h "${DB_HOST}" -P "${DB_PORT}" -u "${DB_USER}" -p"${DB_PASSWORD}" \
        ${DUMP_OPTS} "${DB_NAME}" 2>>"${BACKUP_LOG}" | gzip > "${BACKUP_FILE}"
fi

# 检查备份结果
if [ ${PIPESTATUS[0]} -ne 0 ]; then
    error_exit "mysqldump执行失败，请检查日志: ${BACKUP_LOG}"
fi

END_TIME=$(date +%s)
DURATION=$((END_TIME - START_TIME))

# 获取备份文件大小
BACKUP_SIZE=$(du -h "${BACKUP_FILE}" | cut -f1)
log "备份完成！耗时: ${DURATION}秒，文件大小: ${BACKUP_SIZE}"

# 验证备份文件完整性
log "正在验证备份文件完整性..."
if gzip -t "${BACKUP_FILE}" 2>/dev/null; then
    log "备份文件完整性验证通过"
else
    error_exit "备份文件完整性验证失败！"
fi

# 清理过期备份
log "正在清理${RETENTION_DAYS}天前的过期备份..."
DELETED_COUNT=0
find "${BACKUP_DIR}" -name "${DB_NAME}_*.sql.gz" -type f -mtime +${RETENTION_DAYS} | while read -r old_file; do
    log "删除过期备份: $(basename "${old_file}")"
    rm -f "${old_file}"
    DELETED_COUNT=$((DELETED_COUNT + 1))
done

# 清理过期日志
find "${BACKUP_LOG_DIR}" -name "backup_*.log" -type f -mtime +${RETENTION_DAYS} -delete 2>/dev/null || true

# 清理超过7天的cron日志
find "${BACKUP_LOG_DIR}" -name "cron.log" -type f -mtime +7 -delete 2>/dev/null || true

log "清理完成"

# 统计当前备份数量
BACKUP_COUNT=$(find "${BACKUP_DIR}" -name "${DB_NAME}_*.sql.gz" -type f | wc -l)
log "当前备份数量: ${BACKUP_COUNT}"

log "========== MySQL数据库备份结束 =========="

# 输出备份信息（供外部脚本解析）
echo "BACKUP_FILE=${BACKUP_FILE}"
echo "BACKUP_SIZE=${BACKUP_SIZE}"
echo "BACKUP_DURATION=${DURATION}s"
echo "BACKUP_STATUS=SUCCESS"