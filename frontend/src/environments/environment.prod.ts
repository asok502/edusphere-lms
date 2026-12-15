// Production build is served behind the nginx container, which reverse-proxies
// /api to the backend service -- see frontend/nginx.conf.
export const environment = {
  production: true,
  apiUrl: '/api',
};
