# Dockerfile
# Stage 1: 使用带包管理器的 Debian 镜像下载 mc 二进制
FROM debian:bookworm-slim AS downloader

# 设置非交互式环境
ENV DEBIAN_FRONTEND=noninteractive

# 安装 curl 和 ca-certificates
RUN apt-get update && apt-get install -y --no-install-recommends curl ca-certificates \
    && rm -rf /var/lib/apt/lists/*

# 下载 mc 工具
RUN curl -fsSL https://dl.min.io/client/mc/release/linux-amd64/mc -o /mc \
    && chmod +x /mc

# Stage 2: 基于官方 MinIO 镜像，复制 mc 二进制
FROM minio/minio:RELEASE.2025-09-07T16-13-09Z

# 从 downloader 阶段复制 mc 二进制到 /usr/local/bin
COPY --from=downloader /mc /usr/local/bin/mc

# 确保 mc 可执行并创建符号链接
RUN chmod +x /usr/local/bin/mc \
    && ln -sf /usr/local/bin/mc /usr/bin/mc

# 保持父镜像的 entrypoint/command
