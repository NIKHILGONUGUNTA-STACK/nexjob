# Multi-stage Dockerfile for NexJob Frontend
FROM node:22-alpine AS builder
WORKDIR /app
RUN npm install -g pnpm
COPY package.json pnpm-lock.yaml* ./
RUN pnpm install --frozen-lockfile || pnpm install
COPY . .
RUN pnpm run build

FROM node:22-alpine AS runner
WORKDIR /app
RUN npm install -g pnpm
COPY --from=builder /app/package.json ./
COPY --from=builder /app/dist ./dist
RUN pnpm add -g serve

EXPOSE 3000
CMD ["serve", "-s", "dist", "-l", "3000"]
