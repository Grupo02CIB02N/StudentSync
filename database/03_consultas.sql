/* =====================================================================
   StudentSync · 03_consultas.sql · Consultas de negocio (Guía 2)
   Son la base de las pantallas Resumen y Finanzas y de las métricas del bot.
   ===================================================================== */
USE StudentSync;
GO

DECLARE @idUsuario INT = 1;
DECLARE @hoy DATE = CAST(SYSDATETIME() AS DATE);
DECLARE @inicioMes DATE = DATEFROMPARTS(YEAR(@hoy), MONTH(@hoy), 1);

/* 1. UPDATE con regla de negocio: una deuda totalmente pagada pasa a estado 'Pagada' */
UPDATE Deuda
SET estado = 'Pagada'
WHERE estado = 'Pendiente' AND montoPagado = montoTotal;

/* 2. Balance del mes (ingresos - gastos) · HU-07 */
SELECT
    SUM(CASE WHEN tipo = 'Ingreso' THEN monto ELSE 0 END) AS ingresos,
    SUM(CASE WHEN tipo = 'Gasto'   THEN monto ELSE 0 END) AS gastos,
    SUM(CASE WHEN tipo = 'Ingreso' THEN monto ELSE -monto END) AS balance
FROM Movimiento
WHERE idUsuario = @idUsuario AND fecha >= @inicioMes AND fecha < DATEADD(MONTH, 1, @inicioMes);

/* 3. JOIN + GROUP BY: gasto por categoría del mes, de mayor a menor */
SELECT c.nombre AS categoria, COUNT(*) AS movimientos, SUM(m.monto) AS total
FROM Movimiento m
JOIN Categoria c ON c.idCategoria = m.idCategoria
WHERE m.idUsuario = @idUsuario AND m.tipo = 'Gasto'
  AND m.fecha >= @inicioMes AND m.fecha < DATEADD(MONTH, 1, @inicioMes)
GROUP BY c.nombre
ORDER BY total DESC;

/* 4. Presupuestos excedidos del mes (JOIN de 3 tablas + HAVING) · HU-14 */
SELECT c.nombre AS categoria, p.montoLimite, SUM(m.monto) AS gastado,
       SUM(m.monto) - p.montoLimite AS exceso
FROM Presupuesto p
JOIN Categoria c   ON c.idCategoria = p.idCategoria
JOIN Movimiento m  ON m.idCategoria = p.idCategoria AND m.idUsuario = p.idUsuario AND m.tipo = 'Gasto'
                  AND YEAR(m.fecha) = p.anio AND MONTH(m.fecha) = p.mes
WHERE p.idUsuario = @idUsuario AND p.anio = YEAR(@hoy) AND p.mes = MONTH(@hoy)
GROUP BY c.nombre, p.montoLimite
HAVING SUM(m.monto) > p.montoLimite;

/* 5. Próximas actividades de los siguientes 7 días · Resumen */
SELECT a.tipo, a.titulo, a.curso, a.inicio, a.fin, c.nombre AS categoria
FROM Actividad a
LEFT JOIN Categoria c ON c.idCategoria = a.idCategoria
WHERE a.idUsuario = @idUsuario
  AND a.inicio >= SYSDATETIME() AND a.inicio < DATEADD(DAY, 7, SYSDATETIME())
ORDER BY a.inicio;

/* 6. Tareas vencidas sin completar · Resumen */
SELECT titulo, fechaLimite
FROM Tarea
WHERE idUsuario = @idUsuario AND completada = 0 AND fechaLimite < SYSDATETIME()
ORDER BY fechaLimite;

/* 7. Métrica del bot (RNF-04 y RNF-05): consumo de tokens y % resuelto localmente */
SELECT
    COUNT(*) AS capturas,
    AVG(CASE WHEN procesadoPor = 'IA' THEN CAST(tokensEntrada + tokensSalida AS FLOAT) END) AS tokensPromedioIA,
    100.0 * SUM(CASE WHEN procesadoPor = 'Local' THEN 1 ELSE 0 END)
          / NULLIF(SUM(CASE WHEN tipoEntrada = 'Texto' THEN 1 ELSE 0 END), 0) AS pctTextoLocal,
    100.0 * SUM(CASE WHEN estado = 'Confirmada' THEN 1 ELSE 0 END) / COUNT(*) AS pctConfirmadas
FROM CapturaBot;
