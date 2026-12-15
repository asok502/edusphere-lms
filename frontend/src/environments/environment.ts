// Local development config. `ng serve --proxy-config proxy.conf.json` forwards /api
// to the Spring Boot backend running on 8082, so this absolute URL is only needed
// for tooling that bypasses the dev-server proxy (e.g. direct curl testing).
export const environment = {
  production: false,
  apiUrl: 'http://localhost:8082/api',
};
