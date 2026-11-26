# Microservicio plazoleta

Restaurantes, platos, empleados y pedidos. Arquitectura hexagonal.
Depende de **usuarios** (8081), **mensajeria** (8083) y **trazabilidad** (8084, opcional: si no está, solo se registra una advertencia).
Comparte el secreto JWT con los demás microservicios.

## Ejecutar
`mvn spring-boot:run` (puerto 8082).

## Endpoints
| Método | Ruta | Rol |
|---|---|---|
| POST | /api/v1/restaurants | ADMIN |
| GET | /api/v1/restaurants?page=0&size=10 | CLIENTE |
| POST | /api/v1/restaurants/{id}/employees | PROPIETARIO |
| POST | /api/v1/dishes | PROPIETARIO |
| PUT | /api/v1/dishes/{id} | PROPIETARIO |
| DELETE | /api/v1/dishes/{id} | PROPIETARIO |
| GET | /api/v1/restaurants/{id}/dishes?category=&page=0&size=10 | CLIENTE |
| POST | /api/v1/orders | CLIENTE |
| GET | /api/v1/orders?status=PENDIENTE&page=0&size=10 | EMPLEADO |
| PATCH | /api/v1/orders/{id}/assign | EMPLEADO |
| PATCH | /api/v1/orders/{id}/ready | EMPLEADO |
| PATCH | /api/v1/orders/{id}/deliver | EMPLEADO |
| PATCH | /api/v1/orders/{id}/cancel | CLIENTE |
