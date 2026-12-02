# Railway: MySQL y API de MHM Store

## 1. Base de datos

En el mismo proyecto de Railway, crear el servicio **MySQL**. Debe mostrar `ACTIVE`.
No habilitar acceso público a la base de datos. Railway proporciona `MYSQLHOST`,
`MYSQLPORT`, `MYSQLDATABASE`, `MYSQLUSER` y `MYSQLPASSWORD`.

## 2. API Spring Boot

Crear un servicio desde este repositorio, rama que incluya el `Dockerfile` de la raíz.
El directorio raíz del servicio es `/`. Railway construye la imagen con Docker.

Configurar las siguientes variables **en el servicio de la API**, no en MySQL:

| Nombre | Valor en Railway |
| --- | --- |
| `DB_URL` | `jdbc:mysql://${{MySQL.MYSQLHOST}}:${{MySQL.MYSQLPORT}}/${{MySQL.MYSQLDATABASE}}` |
| `DB_USERNAME` | `${{MySQL.MYSQLUSER}}` |
| `DB_PASSWORD` | `${{MySQL.MYSQLPASSWORD}}` |
| `JWT_SECRET_BASE64` | Clave aleatoria Base64 que decodifique a 32 bytes o más. Guardar solo en Railway. |
| `BOOTSTRAP_ADMIN_EMAIL` | Correo de la cuenta administradora de demostración. |
| `BOOTSTRAP_ADMIN_PASSWORD` | Contraseña de la cuenta administradora; guardar solo en Railway. |

Si el servicio de base de datos tiene otro nombre, sustituir `MySQL` en las referencias
por ese nombre exacto. Railway suministra `PORT` automáticamente y la API lo lee
mediante `server.port=${PORT:8080}`. No configurar `PORT=8080` manualmente.

Después de desplegar, generar el dominio público **solo para la API** y comprobar:

1. `https://DOMINIO-API/v3/api-docs` responde con el documento OpenAPI.
2. `https://DOMINIO-API/swagger-ui/index.html` abre Swagger UI.
3. Los logs muestran que Flyway aplicó las migraciones y la aplicación inició.
4. El login con el administrador de demostración responde correctamente.

Compartir con el siguiente integrante el dominio público de la API, sin compartir
contraseñas ni el secreto JWT. Después de desplegar Angular, definir en la API
`CORS_ALLOWED_ORIGINS=https://DOMINIO-FRONTEND` y volver a desplegar.

## Imágenes de productos

La API guarda las imágenes subidas en `uploads/productos` dentro del contenedor.
Ese directorio no persiste tras un redespliegue. Antes de usar imágenes subidas
en una demo persistente, adaptar el almacenamiento a un bucket de Railway (o
adjuntar un volumen al servicio de la API en un plan que lo permita). La base
MySQL debe conservar su propio volumen.
