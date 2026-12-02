# Avance 1: diseño y API inicial

## Objetivo

Definir el problema de MHM Store y crear una primera API REST para registrar, consultar y actualizar mochilas y su disponibilidad.

## Trabajo realizado

- Se identificaron los recursos Producto, Almacén e Inventario y sus relaciones.
- Se diseñó una matriz de endpoints GET, POST, PUT, PATCH y DELETE con entradas, respuestas y códigos HTTP.
- Se organizó el backend en Controller → Service → Repository, con inyección por constructor.
- Se implementó el CRUD inicial, filtros y validaciones de datos y errores 400, 404 y 409.
- Se prepararon pruebas de servicios y controladores, peticiones Postman y pasos de ejecución.

Esta fase comenzó como un CRUD sin persistencia definitiva. El código actual representa su evolución y ya utiliza MySQL.

## Evidencia y resultado

La [matriz de métodos HTTP](MATRIZ_METODOS_HTTP.md) y el [README](../README.md) describen los contratos y endpoints. El resultado fue una base funcional para incorporar seguridad, persistencia, compras e interfaz web en los avances siguientes.
