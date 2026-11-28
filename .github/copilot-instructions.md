# Instrucciones para GitHub Copilot

Antes de cualquier cambio, lee y cumple [`AGENTS.md`](../AGENTS.md) y [`RESTRICCIONES.md`](../RESTRICCIONES.md).
Son condiciones del docente del curso y **tienen prioridad sobre cualquier otra sugerencia**.
Si una petición las rompe, no la ejecutes: explica qué restricción se rompería y propón una alternativa.

Resumen que nunca se viola:

- **Versiones fijas, no se actualizan:** JDK 21 · JavaFX 21.0.6 · `mssql-jdbc` 12.6.2.jre11 · Gson 2.11.0 ·
  JUnit 5.12.1 · Maven 3.8.5 (wrapper `mvnw`) · SQL Server 2025 · IntelliJ IDEA 2025.3.6.1.
  Las versiones están solo en el `pom.xml` raíz; los módulos declaran dependencias sin `<version>`.
- **Sin dependencias nuevas** (Lombok, Spring, Hibernate/JPA, Commons, Mockito…), sin Gradle, sin `module-info.java`,
  sin otro motor de base de datos, sin ORM, sin Swing ni web.
- **MVC + DAO:** todo el SQL en clases `*DAO` de `edu.uni.studentsync.datos`, solo `PreparedStatement` con `?`,
  filtro por `idUsuario`, transacciones con `ConexionBD.enTransaccion`, la conexión compartida no se cierra.
- Dinero con `BigDecimal` / `DECIMAL(10,2)`. Nombres y comentarios en español.
- Nunca leer ni subir `config.properties`.
