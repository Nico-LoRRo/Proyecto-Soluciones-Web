// Configuración de producción (Docker / Nginx reverse proxy)
export const environment = {
  // Nginx redirige /api/* al contenedor backend:8080 por la red interna Docker
  apiUrl: '/api',
};
