# MHM Store: Angular y comprobación final en Railway

La base MySQL, la API Spring Boot y el bucket `Imagenes` ya están en el proyecto de Railway.
Antes de crear el frontend, integrar la rama con los Dockerfiles en `main` y configurar
el servicio de la API para que despliegue desde `main` (directorio raíz `/`).

## Servicio Angular

1. En el mismo proyecto de Railway, crear un servicio desde el repositorio GitHub.
2. En **Settings → Source**, seleccionar `main` y fijar **Root Directory** a `/frontend`.
   Railway detectará `frontend/Dockerfile`. No usar `npm start` como comando de inicio:
   el contenedor sirve la compilación Angular mediante Nginx en el puerto `8080`.
3. En **Variables** del nuevo servicio, definir exactamente:

   `MHM_API_BASE=https://proyecto-de-desarrolo-web-integrado-production.up.railway.app/api/v1`

   Es una URL pública de la API (no contiene contraseñas). Aplicar los cambios y esperar
   a que el despliegue aparezca como `Success`.
4. En **Settings → Networking → Public Networking**, generar el dominio del frontend
   apuntando al puerto `8080`. Copiar la URL completa `https://...`.
5. En **Variables** del servicio de la API, definir `CORS_ALLOWED_ORIGINS` con el
   origen exacto del frontend (sin `/` al final). Si también se desea desarrollo local:

   `CORS_ALLOWED_ORIGINS=https://marvelous-amazement-production-ea103716.up.railway.app,http://localhost:4200,http://127.0.0.1:4200`

   Aplicar y esperar el nuevo despliegue de la API. MySQL no necesita dominio público.

El frontend carga `/config.js` antes de Angular. En desarrollo contiene la URL local;
el contenedor de Railway lo genera al arrancar usando `MHM_API_BASE`. Cambiar esa
variable no requiere reconstruir el bundle Angular. Nginx redirige rutas de la
aplicación como `/inventario` a `index.html` para admitir recargas y enlaces directos.

## Comprobación de extremo a extremo

1. Abrir el dominio del frontend y recargar una ruta interna. Verificar que carga.
2. Entrar con la cuenta administradora creada mediante las variables bootstrap
   de la API. En Inventario, crear primero una categoría y un almacén desde
   sus secciones de gestión; ambos son obligatorios para registrar productos.
3. Crear una mochila con foto. Verificar que se ve en catálogo y que el archivo
   aparece en **Imagenes → Files**. Reiniciar o redesplegar la API y recargar:
   la imagen principal y las fotos de galería deben continuar visibles.
4. Probar el flujo carrito → pedido → pago simulado; comprobar el descuento de
   stock y el reporte de ventas con una cuenta autorizada.
5. Con una cuenta cliente sin permiso `VER_REPORTES`, intentar abrir Reportes:
   debe mostrar aviso y conservar sesión; después debe poder entrar a sus pedidos.
   Para sesión vencida, confirmar que se cierra y redirige al login.
6. Guardar capturas del despliegue `Success` de ambos servicios, las tablas de
   MySQL, la página Angular, el login, producto con imagen, pedido y reporte.
   Ocultar tokens, contraseñas, claves y datos privados en las capturas.

La colección Postman está en `postman/MHM_Store_Semana18.postman_collection.json`.
La evidencia automatizada de esa colección se obtiene en el artifact de GitHub
Actions de `.github/workflows/semana18-postman.yml`.

## Arquitectura y decisiones

Angular (Nginx) llama por HTTPS a la API REST (Spring Boot, Spring Security/JWT).
La API usa MySQL privado con migraciones Flyway y un bucket S3 privado para los
bytes de las imágenes; MySQL conserva los metadatos. Sólo la API y Angular tienen
dominio público. El secreto JWT, la contraseña del administrador y las claves del
bucket permanecen en variables de Railway; no se incluyen en Git. La cuenta demo
se comunica por un canal privado y puede cambiarse en Railway.
