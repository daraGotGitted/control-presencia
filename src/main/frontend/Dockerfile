FROM node:lts-alpine

WORKDIR /app

ENV PORT=8080
ENV HOSTNAME=0.0.0.0

COPY control-presencia-frontend/package*.json ./

RUN npm ci --include=dev

COPY ./control-presencia-frontend .

RUN npm run build

ENV NODE_ENV=production

CMD ["npx", "next", "start", "-p", "3000", "-H", "0.0.0.0"]