# Avance final: despliegue en Railway

## Objetivo

Publicar MHM Store con datos e imágenes persistentes y dejar una demostración reproducible.

## Secuencia

1. Se creó MySQL privado en Railway. La API recibió las referencias DB_URL, DB_USERNAME y DB_PASSWORD; Flyway creó las tablas.
2. Se desplegó Spring Boot desde el Dockerfile de la raíz. Se configuraron PORT, JWT y la cuenta administradora inicial. Se corrigió la generación de URL HTTPS de Swagger detrás del proxy.
3. Se creó el bucket privado Imagenes y se conectó por variables IMAGE_BUCKET_* a la API. ProductoImagenStorage guarda los archivos; MySQL conserva los metadatos.
4. Se desplegó Angular desde /frontend. Su Dockerfile compila con Node y Nginx sirve la web en 8080. MHM_API_BASE genera /config.js con la URL de la API.
5. Se añadió el dominio HTTPS del frontend a CORS_ALLOWED_ORIGINS. La web comenzó a comunicarse con la API. Se confirmó la creación de un almacén y la carga de una mochila con imagen.

## Archivos de despliegue

| Archivo | Propósito |
| --- | --- |
| Dockerfile y .dockerignore | Construir y ejecutar la API con un contexto reducido. |
| frontend/Dockerfile y frontend/.dockerignore | Compilar Angular y servirlo con Nginx. |
| frontend/nginx.conf | Servir rutas Angular en el puerto 8080. |
| frontend/config.js.template y docker-entrypoint-config.sh | Escribir la URL de la API al iniciar. |
| frontend/public/config.js, src/index.html y app/config/api.config.ts | Configuración local y carga de la URL. |
| application.properties, pom.xml y ProductoImagenStorage.java | BD, seguridad, CORS, puerto y almacenamiento S3. |

## Enlaces

- Frontend: https://marvelous-amazement-production-ea103716.up.railway.app/
- API: https://proyecto-de-desarrolo-web-integrado-production.up.railway.app/
- Swagger: https://proyecto-de-desarrolo-web-integrado-production.up.railway.app/swagger-ui/index.html

## Evidencia y pendiente

Se observaron las tablas de MySQL, OpenAPI, login de administrador 200, web operativa e imagen guardada. Postman pasó en GitHub Actions. Aún se debe documentar la imagen después de redesplegar la API y la compra completa en producción. No publicar contraseñas, tokens ni claves.

La explicación detallada está en [la guía TXT](GUIA_DESPLIEGUE_RAILWAY_COMPLETA.txt), [backend](RAILWAY_BACKEND.md) y [frontend](RAILWAY_FRONTEND_FINAL.md). El [informe ejecutivo](Informe_Ejecutivo_Final_MHM_Store.docx) conserva la carátula académica.
