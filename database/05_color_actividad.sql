/* =====================================================================
   StudentSync · 05_color_actividad.sql · Migración (Sprint 4)
   Agrega el color propio de cada actividad (Horarios). Solo hace falta en
   una BD creada antes de este cambio: 01_ddl.sql ya incluye la columna.
   Se puede ejecutar varias veces (no repite el cambio).
   ===================================================================== */

USE StudentSync;
GO

IF COL_LENGTH('Actividad', 'color') IS NULL
    ALTER TABLE Actividad ADD color CHAR(7) NULL
        CONSTRAINT CK_Actividad_Color
        CHECK (color LIKE '#[0-9A-Fa-f][0-9A-Fa-f][0-9A-Fa-f][0-9A-Fa-f][0-9A-Fa-f][0-9A-Fa-f]');
GO

-- Verificación: debe mostrar la columna color (CHAR, 7, admite NULL)
SELECT COLUMN_NAME, DATA_TYPE, CHARACTER_MAXIMUM_LENGTH, IS_NULLABLE
FROM INFORMATION_SCHEMA.COLUMNS
WHERE TABLE_NAME = 'Actividad' AND COLUMN_NAME = 'color';
GO
