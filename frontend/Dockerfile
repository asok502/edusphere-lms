# Build stage -- compiles the Angular app to static assets.
FROM node:22-alpine AS build

WORKDIR /app

COPY package*.json ./
RUN npm ci

COPY . .
RUN npx ng build --configuration production

# Runtime stage -- serves the compiled bundle with nginx. Angular 17+ nests
# the browser output under dist/<project>/browser, which is what gets copied
# here rather than the dist root.
FROM nginx:alpine

COPY --from=build /app/dist/edusphere-frontend/browser /usr/share/nginx/html
COPY nginx.conf /etc/nginx/conf.d/default.conf

EXPOSE 80

CMD ["nginx", "-g", "daemon off;"]
