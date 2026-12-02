FROM node:24-alpine AS build
WORKDIR /app
COPY package.json package-lock.json ./
RUN npm ci
COPY . .
RUN npm run build

FROM nginx:1.28-alpine
COPY nginx.conf /etc/nginx/conf.d/default.conf
COPY config.js.template /opt/config.js.template
COPY docker-entrypoint-config.sh /docker-entrypoint.d/50-mhm-config.sh
RUN sed -i 's/\r$//' /docker-entrypoint.d/50-mhm-config.sh && chmod +x /docker-entrypoint.d/50-mhm-config.sh
COPY --from=build /app/dist/frontend/browser/ /usr/share/nginx/html/
EXPOSE 8080
