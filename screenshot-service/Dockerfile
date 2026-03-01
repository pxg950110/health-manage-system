FROM node:18-alpine

# 安装依赖
RUN apk add --no-cache \
    chromium \
    nss \
    freetype \
    freetype-dev \
    harfbuzz \
    ca-certificates \
    ttf-freefont \
    font-noto-cjk

# 设置 Puppeteer 使用系统 Chromium
ENV PUPPETEER_SKIP_CHROMIUM_DOWNLOAD=true \
    PUPPETEER_EXECUTABLE_PATH=/usr/bin/chromium-browser

WORKDIR /app

# 复制依赖文件
COPY package*.json ./

# 安装 Node.js 依赖
RUN npm ci --only=production

# 复制源代码
COPY . .

# 创建截图目录
RUN mkdir -p /app/screenshots

# 暴露端口
EXPOSE 3001

# 启动服务
CMD ["node", "server.js"]
