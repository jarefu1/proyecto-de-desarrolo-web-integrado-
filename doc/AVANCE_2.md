# Avance 2: persistencia, seguridad y negocio

## Objetivo

Convertir la API inicial en un sistema persistente con usuarios, inventario transaccional y acceso protegido.

## Trabajo realizado

- Se integraron MySQL, Spring Data JPA e Hibernate para guardar usuarios, productos, categorías, almacenes, carritos, pedidos y reportes.
- Se incorporó Flyway. Las migraciones de V1 a V5 crean y amplían el esquema; Hibernate lo valida al iniciar.
- Se añadieron login con JWT, contraseñas BCrypt, roles ADMIN, TRABAJADOR y CLIENTE, y permisos por módulo.
- Los servicios de inventario y pedidos validan existencias y aplican el descuento de stock en transacciones.
- Se implementaron filtros, consultas, reportes, validaciones y respuestas HTTP coherentes.
- Se añadieron pruebas unitarias y de integración para servicios, repositorios, controladores y seguridad.

## Archivos principales

| Ruta | Función |
| --- | --- |
| pom.xml | Dependencias Maven de Spring Boot, JPA, Security, Flyway y pruebas. |
| src/main/resources/application.properties | Configuración de BD, JWT, CORS y servidor. |
| src/main/resources/db/migration/ | Esquema versionado de MySQL. |
| src/main/java/com/mhmstore/api/ | Controladores, servicios, repositorios, entidades y seguridad. |
| src/test/java/com/mhmstore/api/ | Pruebas automatizadas. |

## Resultado

La API conserva los datos, controla el acceso y soporta reglas de negocio de inventario y ventas. El [README](../README.md) contiene sus endpoints y la configuración.
