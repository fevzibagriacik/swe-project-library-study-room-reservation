# KAN-45: web client image. Stage 1 builds the React app with Vite; stage 2 serves it with
# nginx, which also forwards /api to the API container (as the Vite dev server does).
FROM node:24-alpine AS build
WORKDIR /app
COPY package.json package-lock.json ./
RUN npm ci
COPY . .
RUN npm run build

FROM nginx:stable-alpine
COPY nginx.conf /etc/nginx/conf.d/default.conf
COPY --from=build /app/dist /usr/share/nginx/html
EXPOSE 80
