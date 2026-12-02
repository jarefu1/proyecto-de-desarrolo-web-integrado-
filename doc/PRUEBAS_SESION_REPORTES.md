# Comprobación manual: sesión y acceso a Reportes

Ejecutar la API y el frontend (`cd frontend; npm start`) con una cuenta CLIENTE creada desde la página de registro. El cliente recibe `GESTIONAR_PEDIDOS`, pero no `VER_REPORTES`.

1. Iniciar sesión como cliente y abrir directamente `/reportes` en la barra de direcciones. Debe redirigir a `/pedidos` y mostrar el aviso «No tienes permiso para ver Reportes. Puedes consultar tus pedidos.»; el usuario debe continuar autenticado.
2. Cerrar el aviso y volver a abrir `/pedidos`. La petición `GET /api/v1/pedidos` debe responder `200` y mostrar los pedidos del cliente o el estado vacío. La sesión sigue activa.
3. Para probar un vencimiento real, iniciar la API de prueba con `JWT_EXPIRATION_MS=5000`, volver a iniciar sesión y esperar más de 5 segundos. Abrir `/pedidos`: la API debe responder `401`, el navegador debe eliminar `mhm_token`, `mhm_email`, `mhm_rol` y `mhm_permisos`, redirigir a `/login` y mostrar «Tu sesión venció. Inicia sesión nuevamente.».
4. Con una cuenta que tenga `VER_REPORTES`, abrir `/reportes`. Debe mostrar la página normalmente.

No usar `JWT_EXPIRATION_MS=5000` en una instalación normal: se trata solo de una configuración temporal para la comprobación.
