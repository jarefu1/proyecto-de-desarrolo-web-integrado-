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

Crear un bucket privado en el mismo proyecto de Railway y llamarlo `Imagenes`.
Configurar las siguientes **referencias en el servicio de la API**:

| Nombre | Valor en Railway |
| --- | --- |
| `IMAGE_BUCKET_NAME` | `${{Imagenes.BUCKET}}` |
| `IMAGE_BUCKET_ENDPOINT` | `${{Imagenes.ENDPOINT}}` |
| `IMAGE_BUCKET_REGION` | `${{Imagenes.REGION}}` |
| `IMAGE_BUCKET_ACCESS_KEY` | `${{Imagenes.ACCESS_KEY_ID}}` |
| `IMAGE_BUCKET_SECRET_KEY` | `${{Imagenes.SECRET_ACCESS_KEY}}` |

Si el bucket tiene otro nombre, reemplazar `Imagenes` en las referencias. No
copiar credenciales al repositorio ni compartirlas en capturas. Railway usa el
bucket S3 privado para persistir los bytes y MySQL guarda los metadatos y los
nombres. La API entrega las imágenes mediante los endpoints existentes.

Comprobar subiendo una imagen de producto y otra de galería. Reiniciar o
redesplegar la API y verificar que ambas siguen visibles. Los archivos que se
hubieran subido antes de configurar el bucket quedaron en el contenedor viejo;
habrá que volver a subirlos. Sin configuración de bucket, el almacenamiento
local sigue funcionando para desarrollo, pero no persiste en Railway.
