/* =====================================================================
   StudentSync · 04_datos_carga.sql · Datos de carga para medir el RNF-02
   "El Resumen carga en menos de 2 s con 1 000 movimientos y 500 actividades."
   Crea el usuario 'carga' (contraseña demo2026) con:
     - 6 categorías, 1 000 movimientos en los últimos 90 días, 500 actividades
       entre 30 días atrás y 30 días adelante, 50 tareas y 4 presupuestos del mes.
   Ejecutar DESPUÉS de 01_ddl.sql y 02_datos.sql. Se puede ejecutar varias veces:
   si el usuario 'carga' ya existe, no hace nada. Para quitarlo, ver el final.
   ===================================================================== */
USE StudentSync;
GO

IF EXISTS (SELECT 1 FROM Usuario WHERE usuario = 'carga')
BEGIN
    PRINT 'El usuario carga ya existe: no se insertó nada.';
    RETURN;
END;

DECLARE @hoy DATE = CAST(SYSDATETIME() AS DATE);

/* Mismo hash y sal que el usuario demo: contraseña demo2026 */
INSERT INTO Usuario (usuario, nombres, email, claveHash, sal)
VALUES ('carga', N'Usuario de Carga', 'carga@studentsync.test',
        'OfNvkpyUwqIOZD2cDMDfAmTZLkIeyDTDuDCW9k0A1ow=', 'vMJSaBIBKcL7zzE0YH2AbA==');
DECLARE @u INT = SCOPE_IDENTITY();

INSERT INTO Categoria (idUsuario, nombre, ambito, color) VALUES
 (@u, N'Universidad', 'Actividad', '#4A6FA5'),
 (@u, N'Trabajo',     'Actividad', '#2E9E6B'),
 (@u, N'Comida',      'Finanzas',  '#E07A2E'),
 (@u, N'Transporte',  'Finanzas',  '#3A86FF'),
 (@u, N'Materiales',  'Finanzas',  '#8338EC'),
 (@u, N'Ingresos',    'Finanzas',  '#2A9D8F');

DECLARE @uni INT = (SELECT idCategoria FROM Categoria WHERE idUsuario = @u AND nombre = N'Universidad');
DECLARE @trabajo INT = (SELECT idCategoria FROM Categoria WHERE idUsuario = @u AND nombre = N'Trabajo');
DECLARE @comida INT = (SELECT idCategoria FROM Categoria WHERE idUsuario = @u AND nombre = N'Comida');
DECLARE @transporte INT = (SELECT idCategoria FROM Categoria WHERE idUsuario = @u AND nombre = N'Transporte');
DECLARE @materiales INT = (SELECT idCategoria FROM Categoria WHERE idUsuario = @u AND nombre = N'Materiales');
DECLARE @ingresos INT = (SELECT idCategoria FROM Categoria WHERE idUsuario = @u AND nombre = N'Ingresos');

/* Tabla de números 1..1000 (sin bucles) */
WITH n AS (
    SELECT TOP (1000) ROW_NUMBER() OVER (ORDER BY (SELECT NULL)) AS i
    FROM sys.all_objects a CROSS JOIN sys.all_objects b
)
SELECT i INTO #n FROM n;

/* 1 000 movimientos: 1 de cada 10 es ingreso */
INSERT INTO Movimiento (idUsuario, idCategoria, tipo, monto, fecha, descripcion, metodoPago, origen)
SELECT @u,
       CASE WHEN i % 10 = 0 THEN @ingresos WHEN i % 3 = 0 THEN @transporte WHEN i % 3 = 1 THEN @comida ELSE @materiales END,
       CASE WHEN i % 10 = 0 THEN 'Ingreso' ELSE 'Gasto' END,
       CAST(CASE WHEN i % 10 = 0 THEN 150 + (i % 7) * 25 ELSE 2 + (i * 37) % 60 END + 0.50 AS DECIMAL(10,2)),
       DATEADD(DAY, -(i % 90), @hoy),
       CONCAT(N'Movimiento de carga ', i),
       CASE WHEN i % 10 = 0 THEN NULL ELSE CHOOSE(i % 4 + 1, 'Efectivo', 'Yape', 'Tarjeta', 'Plin') END,
       CASE WHEN i % 3 = 0 THEN 'Bot' ELSE 'Manual' END
FROM #n;

/* 500 actividades de 1 a 2 horas entre las 7:00 y las 20:00 */
INSERT INTO Actividad (idUsuario, idCategoria, tipo, titulo, curso, lugar, inicio, fin, recordatorioMin, origen)
SELECT @u,
       CASE WHEN i % 4 = 0 THEN @trabajo ELSE @uni END,
       CHOOSE(i % 3 + 1, 'Clase', 'Examen', 'Evento'),
       CONCAT(N'Actividad de carga ', i),
       CASE WHEN i % 3 = 2 THEN NULL ELSE CONCAT('CB', 100 + i % 9) END,
       CONCAT(N'Aula R', i % 5 + 1, '-', 100 + i % 30),
       DATEADD(HOUR, 7 + i % 13, CAST(DATEADD(DAY, i % 61 - 30, @hoy) AS DATETIME2(0))),
       DATEADD(HOUR, 8 + i % 13 + i % 2, CAST(DATEADD(DAY, i % 61 - 30, @hoy) AS DATETIME2(0))),
       CASE WHEN i % 5 = 0 THEN NULL ELSE 30 END,
       CASE WHEN i % 4 = 0 THEN 'Bot' ELSE 'Manual' END
FROM #n WHERE i <= 500;

/* 50 tareas, la mitad vencidas */
INSERT INTO Tarea (idUsuario, idCategoria, titulo, fechaLimite, origen)
SELECT @u, @uni, CONCAT(N'Tarea de carga ', i), DATEADD(DAY, i - 25, CAST(@hoy AS DATETIME2(0))), 'Manual'
FROM #n WHERE i <= 50;

/* Presupuestos del mes actual */
INSERT INTO Presupuesto (idUsuario, idCategoria, anio, mes, montoLimite) VALUES
 (@u, @comida,     YEAR(@hoy), MONTH(@hoy), 300.00),
 (@u, @transporte, YEAR(@hoy), MONTH(@hoy), 200.00),
 (@u, @materiales, YEAR(@hoy), MONTH(@hoy), 150.00),
 (@u, @ingresos,   YEAR(@hoy), MONTH(@hoy), 999.00);

DROP TABLE #n;

/* Verificación */
SELECT 'Movimiento' AS tabla, COUNT(*) AS filas FROM Movimiento WHERE idUsuario = @u
UNION ALL SELECT 'Actividad', COUNT(*) FROM Actividad WHERE idUsuario = @u
UNION ALL SELECT 'Tarea', COUNT(*) FROM Tarea WHERE idUsuario = @u;
GO

/* ---------- Para quitar los datos de carga (ejecutar solo este bloque) ----------
DECLARE @u INT = (SELECT idUsuario FROM Usuario WHERE usuario = 'carga');
DELETE FROM Presupuesto WHERE idUsuario = @u;
DELETE FROM Tarea       WHERE idUsuario = @u;
DELETE FROM Actividad   WHERE idUsuario = @u;
DELETE FROM Movimiento  WHERE idUsuario = @u;
DELETE FROM Categoria   WHERE idUsuario = @u;
DELETE FROM Usuario     WHERE idUsuario = @u;
------------------------------------------------------------------------------- */
