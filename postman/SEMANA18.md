# Semana 18: registro, compra, pago, stock y reporte

Importa `MHM_Store_Semana18.postman_collection.json` y ejecútala **completa y en orden** con Collection Runner o Newman. La colección usa un administrador de pruebas y registra un cliente nuevo en cada ejecución. Crea una categoría, un almacén y un producto de prueba únicos; deja esos registros en la base de datos de pruebas.

## Preparación

- API Spring Boot en `http://localhost:8080` con MySQL y un administrador bootstrap configurado. `GET /api/v1/productos` debe devolver JSON (`[]` o una lista); una página HTML de nginx indica que ese puerto apunta al frontend y debes cambiar `baseUrl` al puerto real de la API.
- En Postman, define las variables de entorno `adminEmail` y `adminPassword`. `baseUrl` es `http://localhost:8080` salvo que se cambie en la colección.
- No escribas contraseñas reales en la colección ni subas exportaciones con tokens. Usa una base de datos de pruebas: la compra modifica stock y genera registros persistentes.

## Qué comprueba

1. Login de administrador, creación de categoría, almacén y producto con cinco unidades.
2. Registro público de cliente (aunque se envíe `rol: ADMIN`, la API debe devolver `CLIENTE`) y login.
3. Carrito propio, dos unidades, envío a caja, pedido pendiente y stock reducido a tres.
4. Pago simulado con tarjeta, pedido completado, historial y stock sin un segundo descuento.
5. Cliente sin acceso a reportes (`403`), generación de reporte por administrador y detalle que incluye la compra.
6. Errores esperados: `400`, `401`, `403`, `404` y `409` (registro duplicado, login incorrecto, carrito, pedido y pago).

Cada petición comprueba el código HTTP; las peticiones principales verifican también datos y relaciones entre respuestas. Si falla alguna petición, el resultado de la colección **no** cuenta como aprobado.

## Evidencia reproducible

El workflow `.github/workflows/semana18-postman.yml` se ejecuta al subir la rama `AngelesHerrera7/semana18-postman`, al abrir un pull request o manualmente. Levanta MySQL y la API, instala Newman y ejecuta la colección. En **Actions → Semana 18 - Postman → ejecución → Artifacts**, descarga `semana18-postman-evidencia`: contiene el resumen y `newman-junit.xml`. Guarda una captura de la ejecución verde con todas las peticiones aprobadas. No presentes como evidencia de aprobación una ejecución que haya fallado.

Para ejecutarla localmente, instala Newman (`npm install -g newman`) y usa tus credenciales de administrador de pruebas desde variables de entorno:

```powershell
New-Item -ItemType Directory -Force evidencia/semana18 | Out-Null
newman run postman/MHM_Store_Semana18.postman_collection.json --env-var "adminEmail=$env:BOOTSTRAP_ADMIN_EMAIL" --env-var "adminPassword=$env:BOOTSTRAP_ADMIN_PASSWORD" --reporters cli,junit --reporter-junit-export evidencia/semana18/newman-junit.xml
```

Si ejecutas Postman Desktop, selecciona toda la colección en Collection Runner y guarda la captura del resumen final con cero fallos.
