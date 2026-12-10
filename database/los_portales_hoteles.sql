-- =====================================================================
-- LP Los Portales Hoteles - Script de base de datos (MySQL 8.0.16+)
-- Basado en el modelo físico (3.6) del Avance de Proyecto 3
-- =====================================================================
CREATE DATABASE IF NOT EXISTS los_portales_hoteles
  CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
USE los_portales_hoteles;

CREATE TABLE IF NOT EXISTS Sede (
  idSede    INT AUTO_INCREMENT PRIMARY KEY,
  nombre    VARCHAR(100) NOT NULL,
  direccion VARCHAR(200),
  ciudad    VARCHAR(80)  NOT NULL
);

CREATE TABLE IF NOT EXISTS Huesped (
  idHuesped INT AUTO_INCREMENT PRIMARY KEY,
  nombres   VARCHAR(100) NOT NULL,
  apellidos VARCHAR(100) NOT NULL,
  documento VARCHAR(20)  NOT NULL UNIQUE,
  telefono  VARCHAR(20),
  correo    VARCHAR(120)
);

CREATE TABLE IF NOT EXISTS Habitacion (
  idHabitacion INT AUTO_INCREMENT PRIMARY KEY,
  idSede       INT NOT NULL,
  numero       VARCHAR(10) NOT NULL,
  tipo         VARCHAR(50) NOT NULL,
  precioNoche  DECIMAL(10,2) NOT NULL,
  estado       VARCHAR(20) NOT NULL DEFAULT 'Disponible',
  CONSTRAINT fk_habitacion_sede FOREIGN KEY (idSede) REFERENCES Sede(idSede),
  CONSTRAINT uq_habitacion_sede_numero UNIQUE (idSede, numero),
  CONSTRAINT chk_precio_noche CHECK (precioNoche >= 0),
  CONSTRAINT chk_estado_habitacion CHECK (estado IN ('Disponible','Reservada','Ocupada'))
);

CREATE TABLE IF NOT EXISTS Reserva (
  idReserva    INT AUTO_INCREMENT PRIMARY KEY,
  idHuesped    INT NOT NULL,
  idHabitacion INT NOT NULL,
  fechaReserva DATE NOT NULL,
  fechaEntrada DATE NOT NULL,
  fechaSalida  DATE NOT NULL,
  estado       VARCHAR(20) NOT NULL DEFAULT 'Pendiente',
  montoTotal   DECIMAL(10,2) NOT NULL DEFAULT 0,
  CONSTRAINT fk_reserva_huesped    FOREIGN KEY (idHuesped)    REFERENCES Huesped(idHuesped),
  CONSTRAINT fk_reserva_habitacion FOREIGN KEY (idHabitacion) REFERENCES Habitacion(idHabitacion),
  CONSTRAINT chk_fechas_reserva CHECK (fechaSalida > fechaEntrada),
  CONSTRAINT chk_monto_reserva  CHECK (montoTotal >= 0),
  CONSTRAINT chk_estado_reserva CHECK (estado IN ('Pendiente','Confirmada','Finalizada','Cancelada')),
  INDEX idx_reserva_disponibilidad (idHabitacion, fechaEntrada, fechaSalida)
);

CREATE TABLE IF NOT EXISTS Estadia (
  idEstadia         INT AUTO_INCREMENT PRIMARY KEY,
  idReserva         INT NOT NULL UNIQUE,
  fechaHoraCheckIn  DATETIME,
  fechaHoraCheckOut DATETIME,
  observaciones     TEXT,
  CONSTRAINT fk_estadia_reserva FOREIGN KEY (idReserva) REFERENCES Reserva(idReserva),
  CONSTRAINT chk_fechas_estadia CHECK (
    fechaHoraCheckOut IS NULL OR fechaHoraCheckIn IS NULL OR fechaHoraCheckOut >= fechaHoraCheckIn)
);

CREATE TABLE IF NOT EXISTS ComprobantePago (
  idComprobante   INT AUTO_INCREMENT PRIMARY KEY,
  idEstadia       INT NOT NULL UNIQUE,
  fechaEmision    DATE NOT NULL,
  monto           DECIMAL(10,2) NOT NULL,
  metodoPago      VARCHAR(30) NOT NULL,
  tipoComprobante VARCHAR(30) NOT NULL,
  CONSTRAINT fk_comprobante_estadia FOREIGN KEY (idEstadia) REFERENCES Estadia(idEstadia),
  CONSTRAINT chk_monto_comprobante CHECK (monto >= 0)
);

-- ------------------------- Datos de prueba ---------------------------
INSERT INTO Sede (nombre, direccion, ciudad) VALUES
  ('LP Los Portales Piura', 'Sede Piura', 'Piura'),
  ('LP Los Portales Cusco', 'Sede Cusco', 'Cusco'),
  ('LP Los Portales Tarma', 'Sede Tarma', 'Tarma');

INSERT INTO Habitacion (idSede, numero, tipo, precioNoche) VALUES
  (1, '101', 'Simple',   120.00), (1, '102', 'Doble',   180.00), (1, '201', 'Suite', 320.00),
  (2, '101', 'Simple',   150.00), (2, '102', 'Doble',   210.00), (2, '201', 'Suite', 360.00),
  (3, '101', 'Simple',   100.00), (3, '102', 'Doble',   150.00), (3, '201', 'Suite', 280.00);
