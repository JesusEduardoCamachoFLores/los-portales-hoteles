# LP Los Portales Hoteles — Prototipo (Java / Spring Boot)

Sistema de gestión de reservas y control de check-in/check-out (CU01, CU02, CU03).
Patrones: **Capas + MVC + DAO** · Java 17 · Spring Boot 3.3 · MySQL 8.

## Ejecutar
1. Crear la base: `mysql -u root -p < database/los_portales_hoteles.sql`
2. Variables opcionales: `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`, `DB_PASSWORD`
   (por defecto localhost:3306, los_portales_hoteles, root, sin clave).
3. `mvn spring-boot:run` y abrir http://localhost:8080
   (al iniciar, la consola muestra "Conexión exitosa a: los_portales_hoteles").
4. Pruebas: `mvn test`

## Estructura
- `model/`  MODELO: Sede, Huesped, Habitacion, Reserva, Estadia, ComprobantePago
- `dao/`    ACCESO A DATOS: un DAO por entidad (JdbcTemplate, único lugar con SQL)
- `service/` LÓGICA DE NEGOCIO: ReservaService, EstadiaService
- `controller/` CONTROL: ReservaController, EstadiaController, HabitacionController
- `static/index.html` VISTA: FormularioReserva
- `config/ConexionRunner` prueba de conexión a MySQL

## Flujo completo (ejemplo con curl)
```
curl "localhost:8080/api/habitaciones/disponibles?entrada=2026-12-10&salida=2026-12-12"
curl -X POST localhost:8080/api/reservas -H "Content-Type: application/json" -d '{"documento":"12345678","nombres":"Ana","apellidos":"Pérez","telefono":"999111222","correo":"ana@mail.com","idHabitacion":1,"fechaEntrada":"2026-12-10","fechaSalida":"2026-12-12"}'
curl -X PUT  localhost:8080/api/reservas/1/confirmar
curl -X POST localhost:8080/api/estadias/checkin/1        # solo desde la fecha de entrada
curl -X POST localhost:8080/api/estadias/1/checkout -H "Content-Type: application/json" -d '{"metodoPago":"Efectivo","tipoComprobante":"Boleta"}'
```
