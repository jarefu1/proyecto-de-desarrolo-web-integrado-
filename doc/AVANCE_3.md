# Avance 3: Angular y casos de uso integrados

## Objetivo

Conectar la interfaz con la API y completar los recorridos del cliente y del personal de MHM Store.

## Trabajo realizado

- Se crearon páginas Angular de inicio, catálogo, detalle, login, perfil, inventario, usuarios, carrito, pedidos y reportes.
- Inventario permite administrar productos, categorías, almacenes, imágenes, stock y publicación de mochilas.
- El registro crea cuentas cliente. Guardas e interceptor protegen rutas y envían el token a la API.
- El recorrido de compra incluye carrito, pedido, pago simulado, descuento de stock y reporte de ventas. No se procesan cargos reales.
- Un cliente sin permiso para Reportes recibe un aviso y conserva su sesión para sus pedidos; una sesión vencida se cierra.
- Se actualizaron validaciones y mensajes HTTP; la colección Postman de Semana 18 cubre flujos correctos y errores 400, 401, 403, 404 y 409.

## Archivos y evidencia

| Ruta | Función |
| --- | --- |
| frontend/src/app/pages/ | Pantallas y formularios. |
| frontend/src/app/services/ | Comunicación con la API y estado de sesión. |
| frontend/src/app/guards/ y interceptors/ | Rutas protegidas y autenticación HTTP. |
| postman/MHM_Store_Semana18.postman_collection.json | Colección de registro, compra y reporte. |
| .github/workflows/semana18-postman.yml | Ejecuta Newman y publica resultados en GitHub Actions. |

La [guía de Postman](../postman/SEMANA18.md) explica la ejecución. El usuario compartió una ejecución de Actions en estado Success; esa evidencia corresponde a CI, no al despliegue público.
