FROM node:20-alpine AS build

WORKDIR /workspace

COPY package.json package-lock.json ./
RUN npm ci

COPY . .
RUN npm run build

FROM nginx:1.27-alpine

ARG BUILD_DATE=unknown
ARG VCS_REF=unknown

LABEL org.opencontainers.image.title="2026 FIFA World Cup frontend" \
      org.opencontainers.image.description="React frontend for the 2026 FIFA World Cup data platform" \
      org.opencontainers.image.source="https://github.com/jinq60/FIFAWorldCup" \
      org.opencontainers.image.created="${BUILD_DATE}" \
      org.opencontainers.image.revision="${VCS_REF}"

COPY --from=build /workspace/dist /usr/share/nginx/html
