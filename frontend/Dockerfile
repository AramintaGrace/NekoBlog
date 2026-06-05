# ============================================
# 第一阶段：构建阶段
# ============================================
FROM node:18-alpine AS builder

WORKDIR /build

# 先复制 package.json 以利用缓存
COPY package.json package-lock.json ./

# 安装依赖
RUN npm ci

# 复制源码
COPY . .

# 构建生产版本
RUN npm run build

# ============================================
# 第二阶段：运行阶段
# ============================================
FROM nginx:alpine

# 复制构建好的前端文件
COPY --from=builder /build/dist /usr/share/nginx/html

# 复制 nginx 配置
COPY nginx/default.conf /etc/nginx/conf.d/default.conf

# 创建上传目录（用于挂载）
RUN mkdir -p /usr/share/nginx/html/uploads

EXPOSE 80

CMD ["nginx", "-g", "daemon off;"]
