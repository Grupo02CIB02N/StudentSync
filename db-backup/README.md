# Backup de la base de datos

Entregable 1 de la Semana 15 (responsable: I3).

| Dato | Valor |
|---|---|
| Archivo | `StudentSync.bak` *(se genera al cierre del Sprint 4)* |
| Motor | Microsoft SQL Server 2025 Developer Edition |
| Base de datos | `StudentSync` |
| Enlace alternativo | *(si el archivo supera el límite de GitHub, poner aquí el enlace de Drive/OneDrive y el nombre exacto del archivo)* |

## Cómo generarlo (SSMS)
Clic derecho sobre `StudentSync` → *Tasks → Back Up…* → *Backup type: Full* → destino `db-backup/StudentSync.bak`.

O con T-SQL:
```sql
BACKUP DATABASE StudentSync TO DISK = 'C:\ruta\StudentSync\db-backup\StudentSync.bak'
WITH FORMAT, INIT, NAME = 'StudentSync - Backup completo';
```

## Cómo restaurarlo
SSMS: clic derecho en *Databases → Restore Database… → Device* → elegir `StudentSync.bak` → *Files* → marcar *Relocate all files to folder* → *OK*.

O con T-SQL (ajustar las rutas de destino):
```sql
RESTORE FILELISTONLY FROM DISK = 'C:\ruta\StudentSync.bak';   -- muestra los nombres lógicos
RESTORE DATABASE StudentSync FROM DISK = 'C:\ruta\StudentSync.bak'
WITH MOVE 'StudentSync'     TO 'C:\SQLData\StudentSync.mdf',
     MOVE 'StudentSync_log' TO 'C:\SQLData\StudentSync_log.ldf',
     REPLACE;
```

> El backup solo se restaura en **SQL Server 2025** o superior. Las credenciales de prueba incluidas son solo para desarrollo.
