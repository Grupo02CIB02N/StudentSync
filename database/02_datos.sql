/* =====================================================================
   StudentSync · 02_datos.sql · Datos de prueba (Guía de laboratorio 2)
   Ejecutar sobre la BD recién creada con 01_ddl.sql (los IDs empiezan en 1).
   Las fechas son relativas a hoy para que el Resumen siempre muestre datos.

   USUARIOS DE PRUEBA (solo desarrollo): usuario demo, ana, luis, maria, jose
   Contraseña de todos: demo2026 (hash PBKDF2-SHA256, 120 000 iteraciones)
   ===================================================================== */
USE StudentSync;
GO

DECLARE @hoy DATE = CAST(SYSDATETIME() AS DATE);
DECLARE @lunes DATE = DATEADD(DAY, -((DATEPART(WEEKDAY, @hoy) + @@DATEFIRST - 2) % 7), @hoy); -- lunes de esta semana

/* ---------- Usuario ---------- */
INSERT INTO Usuario (usuario, nombres, email, claveHash, sal) VALUES
 ('demo',  N'Estudiante Demo', 'demo@studentsync.test',  'OfNvkpyUwqIOZD2cDMDfAmTZLkIeyDTDuDCW9k0A1ow=', 'vMJSaBIBKcL7zzE0YH2AbA=='),
 ('ana',   N'Ana Torres',      'ana@studentsync.test',   'bIVpyPbtOMSGPfAHKONV4u7t0h4Rj2XIcqpWNgYf0/4=', 'tfudFGAFzHfXX8H0gHn+kg=='),
 ('luis',  N'Luis Ramírez',    'luis@studentsync.test',  '8V/a3tPeui23N/UDGWisowAflOo8vtIDYeFSwZtL0Nc=', 'XjesasCOEOgXx45o22Lqnw=='),
 ('maria', N'María Quispe',    'maria@studentsync.test', 'mYScUExwxr8VSGw5u+ctOqlzpoR3LSxbsZd6rpfmoKE=', '7IOdDKrvhoq1uEw3k5F8Sw=='),
 ('jose',  N'José Huamán',     'jose@studentsync.test',  'gATSQNlB0zk0AnVvshvapBeErysaHe6BSXbunv08oMs=', 'LdCemRBCh19V9guKdnhNTA==');

/* ---------- VinculoTelegram (chatId ficticios) ---------- */
INSERT INTO VinculoTelegram (idUsuario, chatId, fechaVinculo) VALUES
 (2, 100000002, SYSDATETIME()),
 (3, 100000003, SYSDATETIME()),
 (4, 100000004, SYSDATETIME()),
 (5, 100000005, SYSDATETIME());
INSERT INTO VinculoTelegram (idUsuario, codigo, codigoExpira) VALUES
 (1, 'K7M2QX', DATEADD(MINUTE, 10, SYSDATETIME()));   -- demo aún sin vincular

/* ---------- Categoria ---------- */
INSERT INTO Categoria (idUsuario, nombre, ambito, color) VALUES
 (1, N'Universidad',     'Actividad', '#4A6FA5'),  -- 1
 (1, N'Personal',        'Actividad', '#7B61FF'),  -- 2
 (1, N'Trabajo',         'Actividad', '#2E9E6B'),  -- 3
 (1, N'Comida',          'Finanzas',  '#E07A2E'),  -- 4
 (1, N'Transporte',      'Finanzas',  '#3A86FF'),  -- 5
 (1, N'Materiales',      'Finanzas',  '#8338EC'),  -- 6
 (1, N'Entretenimiento', 'Finanzas',  '#FF006E'),  -- 7
 (1, N'Ingresos varios', 'Finanzas',  '#2A9D8F'),  -- 8
 (2, N'Universidad',     'Actividad', '#4A6FA5'),  -- 9
 (2, N'Comida',          'Finanzas',  '#E07A2E');  -- 10

/* ---------- Recurrencia ---------- */
INSERT INTO Recurrencia (frecuencia, intervalo, diasSemana, fechaFin) VALUES
 ('Semanal', 1, 5,  DATEADD(WEEK, 8, @hoy)),   -- 1: lunes y miércoles (1 + 4)
 ('Semanal', 1, 10, DATEADD(WEEK, 8, @hoy)),   -- 2: martes y jueves (2 + 8)
 ('Semanal', 1, 16, DATEADD(WEEK, 8, @hoy)),   -- 3: viernes
 ('Diaria',  1, NULL, DATEADD(WEEK, 2, @hoy)), -- 4
 ('Mensual', 1, NULL, NULL);                   -- 5

/* ---------- Actividad ---------- */
INSERT INTO Actividad (idUsuario, idCategoria, idRecurrencia, tipo, titulo, curso, lugar, docente, pesoPorcentaje, inicio, fin, recordatorioMin, origen) VALUES
 (1, 1, 1,    'Clase',  N'Ingeniería de Software', N'CIB02', N'Aula R1-201', N'Ing. Dávila', NULL,
     DATEADD(HOUR, 8,  CAST(@lunes AS DATETIME2(0))), DATEADD(HOUR, 10, CAST(@lunes AS DATETIME2(0))), 30, 'Manual'),
 (1, 1, 2,    'Clase',  N'Cálculo Integral', N'CB102', N'Aula R2-105', NULL, NULL,
     DATEADD(HOUR, 14, CAST(DATEADD(DAY, 1, @lunes) AS DATETIME2(0))), DATEADD(HOUR, 16, CAST(DATEADD(DAY, 1, @lunes) AS DATETIME2(0))), 30, 'Manual'),
 (1, 1, NULL, 'Examen', N'Examen Parcial', N'CB102', N'Pabellón R', NULL, 30,
     DATEADD(HOUR, 8,  CAST(DATEADD(DAY, 3, @hoy) AS DATETIME2(0))), DATEADD(HOUR, 10, CAST(DATEADD(DAY, 3, @hoy) AS DATETIME2(0))), 1440, 'Bot'),
 (1, 1, NULL, 'Examen', N'Práctica Calificada 3', N'CIB02', N'Aula R1-201', NULL, 20,
     DATEADD(HOUR, 10, CAST(DATEADD(DAY, 6, @hoy) AS DATETIME2(0))), DATEADD(HOUR, 12, CAST(DATEADD(DAY, 6, @hoy) AS DATETIME2(0))), 1440, 'Bot'),
 (1, 3, 3,    'Evento', N'Turno de trabajo', NULL, N'Cafetería', NULL, NULL,
     DATEADD(HOUR, 17, CAST(DATEADD(DAY, 4, @lunes) AS DATETIME2(0))), DATEADD(HOUR, 21, CAST(DATEADD(DAY, 4, @lunes) AS DATETIME2(0))), 60, 'Manual'),
 (2, 9, NULL, 'Examen', N'Examen Final', N'FI204', NULL, NULL, 40,
     DATEADD(HOUR, 9,  CAST(DATEADD(DAY, 10, @hoy) AS DATETIME2(0))), DATEADD(HOUR, 11, CAST(DATEADD(DAY, 10, @hoy) AS DATETIME2(0))), 1440, 'Manual');

/* ---------- Tarea ---------- */
INSERT INTO Tarea (idUsuario, idCategoria, titulo, fechaLimite, completada, fechaCompletada, origen) VALUES
 (1, 1, N'Entregar product backlog del proyecto',  DATEADD(DAY, 2, CAST(@hoy AS DATETIME2(0))), 0, NULL, 'Manual'),
 (1, 1, N'Resolver separata de integrales',        DATEADD(DAY, 1, CAST(@hoy AS DATETIME2(0))), 0, NULL, 'Bot'),
 (1, 2, N'Renovar carné universitario',            DATEADD(DAY, -1, CAST(@hoy AS DATETIME2(0))), 0, NULL, 'Manual'),
 (1, 1, N'Instalar SQL Server y SSMS',             DATEADD(DAY, -3, CAST(@hoy AS DATETIME2(0))), 1, DATEADD(DAY, -4, SYSDATETIME()), 'Manual'),
 (2, 9, N'Leer capítulo 3 de Sommerville',         DATEADD(DAY, 5, CAST(@hoy AS DATETIME2(0))), 0, NULL, 'Manual');

/* ---------- GastoFijo ---------- */
INSERT INTO GastoFijo (idUsuario, idCategoria, descripcion, monto, diaPago) VALUES
 (1, 5, N'Pasaje mensual (tarjeta)', 120.00, 1),
 (1, 7, N'Suscripción de música',     18.90, 15),
 (1, 4, N'Pensión de almuerzos',     250.00, 5),
 (2, 10, N'Menú universitario',      200.00, 1),
 (3, NULL, N'Plan de celular',        39.90, 20);

/* ---------- Movimiento (mes actual) ---------- */
DECLARE @inicioMes DATE = DATEFROMPARTS(YEAR(@hoy), MONTH(@hoy), 1);
INSERT INTO Movimiento (idUsuario, idCategoria, idGastoFijo, tipo, monto, fecha, descripcion, metodoPago, origen) VALUES
 (1, 8, NULL, 'Ingreso', 600.00, @inicioMes,                  N'Propina mensual',          NULL,      'Manual'),
 (1, 8, NULL, 'Ingreso', 350.00, DATEADD(DAY, 9, @inicioMes), N'Pago por turnos de trabajo', NULL,    'Manual'),
 (1, 5, 1,    'Gasto',   120.00, @inicioMes,                  N'Recarga tarjeta de pasaje', 'Yape',    'Manual'),
 (1, 4, 3,    'Gasto',   250.00, DATEADD(DAY, 4, @inicioMes), N'Pensión de almuerzos',      'Transferencia', 'Manual'),
 (1, 4, NULL, 'Gasto',    12.50, @hoy,                        N'Almuerzo',                  'Efectivo', 'Bot'),
 (1, 6, NULL, 'Gasto',    35.00, DATEADD(DAY, 6, @inicioMes), N'Copias y separatas',        'Efectivo', 'Manual'),
 (1, 7, NULL, 'Gasto',    28.00, DATEADD(DAY, 7, @inicioMes), N'Cine',                      'Tarjeta',  'Bot'),
 (2, 10, NULL, 'Gasto',   15.00, @hoy,                        N'Menú',                      'Plin',     'Manual');

/* ---------- Deuda ---------- */
INSERT INTO Deuda (idUsuario, acreedor, montoTotal, montoPagado, fechaVencimiento) VALUES
 (1, N'Hermano',          150.00,  50.00, DATEADD(DAY, 20, @hoy)),
 (1, N'Compañero Luis',    20.00,  20.00, DATEADD(DAY, -2, @hoy)),   -- pagada: la cierra el UPDATE de 03_consultas.sql
 (2, N'Tía Rosa',         300.00, 100.00, DATEADD(MONTH, 2, @hoy)),
 (3, N'Librería',          45.00,   0.00, DATEADD(DAY, 7, @hoy)),
 (4, N'Amiga Carla',       60.00,  60.00, NULL);

/* ---------- Presupuesto (mes actual) ---------- */
INSERT INTO Presupuesto (idUsuario, idCategoria, anio, mes, montoLimite) VALUES
 (1, 4, YEAR(@hoy), MONTH(@hoy), 300.00),
 (1, 5, YEAR(@hoy), MONTH(@hoy), 150.00),
 (1, 6, YEAR(@hoy), MONTH(@hoy),  30.00),   -- excedido a propósito (35.00 gastado)
 (1, 7, YEAR(@hoy), MONTH(@hoy),  60.00),
 (2, 10, YEAR(@hoy), MONTH(@hoy), 250.00);

/* ---------- CapturaBot ---------- */
INSERT INTO CapturaBot (idUsuario, tipoEntrada, archivoUnicoId, textoUsuario, jsonInterpretado, procesadoPor, tokensEntrada, tokensSalida, estado, fechaResolucion) VALUES
 (1, 'Texto',  NULL, N'gasto 12.50 almuerzo', N'{"t":"gasto","m":12.5,"d":"almuerzo"}', 'Local', 0, 0, 'Confirmada', SYSDATETIME()),
 (1, 'Imagen', 'AQADdemo01', N'solo CB102 y CIB02', N'{"items":[{"t":"examen","ti":"Examen Parcial","c":"CB102"}]}', 'IA', 742, 96, 'Confirmada', SYSDATETIME()),
 (1, 'Voz',    'AQADdemo02', NULL, N'{"items":[{"t":"gasto","m":28,"d":"cine"}]}', 'IA', 410, 38, 'Confirmada', SYSDATETIME()),
 (1, 'Texto',  NULL, N'mañana reunión de grupo a las 6', N'{"items":[{"t":"evento","ti":"Reunión de grupo"}]}', 'IA', 215, 41, 'Rechazada', SYSDATETIME()),
 (2, 'Texto',  NULL, N'gasto 15 menu', N'{"t":"gasto","m":15,"d":"menu"}', 'Local', 0, 0, 'Pendiente', NULL);
GO

SELECT 'Usuario' AS tabla, COUNT(*) AS filas FROM Usuario
UNION ALL SELECT 'Categoria', COUNT(*) FROM Categoria
UNION ALL SELECT 'Actividad', COUNT(*) FROM Actividad
UNION ALL SELECT 'Tarea', COUNT(*) FROM Tarea
UNION ALL SELECT 'Movimiento', COUNT(*) FROM Movimiento
UNION ALL SELECT 'CapturaBot', COUNT(*) FROM CapturaBot;
