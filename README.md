# ConexionMysqlLiga — Gestión de Jugadores y Goles (Java + SQLite)

Aplicación de consola desarrollada en **Java** dentro de **Apache NetBeans** para realizar operaciones CRUD (**Crear, Leer, Actualizar y Eliminar**) sobre una base de datos de liga (`Liga.db`) con **SQLite** y el driver JDBC `sqlite-jdbc-3.54.1.0.jar`.

---

## 1. Información general y entorno

* **Lenguaje:** Java (JDK)
* **Entorno de desarrollo (IDE):** Apache NetBeans
* **Base de datos:** SQLite (`Liga.db`)
* **Conector JDBC:** `sqlite-jdbc-3.54.1.0.jar` añadido a las bibliotecas del proyecto
* **Paquete principal:** `conexionmysqlliga`
* **Entrada de datos:** Un único objeto `Scanner` compartido entre métodos para evitar abrir múltiples flujos sobre `System.in`

---

## 2. Estructura del proyecto

```text
ConexionMysqlLiga/
├── Liga.db
└── src/
    └── conexionmysqlliga/
        ├── ConexionMysqlLiga.java   # Clase principal: constantes, menú y CRUD de jugadores/goles
        └── EliminarGol.java         # Clase modularizada para buscar y eliminar goles
```

---

## 3. Modelo de base de datos (`Liga.db`)

La base de datos está formada por 5 tablas relacionadas mediante claves primarias, claves foráneas y restricciones de integridad (`CHECK`, `ON UPDATE CASCADE`, `ON DELETE RESTRICT` / `CASCADE`):

### Tabla `Presidentes`

| Columna | Tipo | Restricciones / Descripción |
| :--- | :--- | :--- |
| `Dni` | `char(9)` | **PK** (`pk_presidentes`). DNI único del presidente |
| `Nombre` | `varchar(40)` | `NOT NULL`. Nombre del presidente |
| `Apellidos` | `varchar(40)` | `NOT NULL`. Apellidos del presidente |
| `Fecha_nac` | `date` | Fecha de nacimiento |
| `Anno` | `YEAR` | `NOT NULL`. Año de inicio en el cargo |

### Tabla `Equipos`

| Columna | Tipo | Restricciones / Descripción |
| :--- | :--- | :--- |
| `Codigo` | `char(5)` | **PK** (`pk_equipos`). Código identificador del equipo (ej. `EQ001`) |
| `Nombre` | `varchar(40)` | `NOT NULL`. Nombre del club |
| `Estadio` | `varchar(40)` | `NOT NULL`. Nombre del estadio |
| `Aforo` | `integer` | Capacidad máxima del estadio |
| `Fundacion` | `date` | Fecha de fundación del club |
| `Ciudad` | `varchar(20)` | `NOT NULL`. Ciudad del equipo |
| `Presidente` | `char(9)` | `NOT NULL`, **FK** (`fk_equiposPresidentes`) -> `Presidentes(Dni)` (`ON UPDATE CASCADE ON DELETE RESTRICT`) |

### Tabla `Partidos`

| Columna | Tipo | Restricciones / Descripción |
| :--- | :--- | :--- |
| `Codigo` | `char(4)` | **PK** (`pk_partidos`). Código identificador del partido (ej. `J242`) |
| `Fecha` | `date` | `NOT NULL`. Fecha de disputa del encuentro |
| `Equipo_local` | `char(5)` | `NOT NULL`, **FK** (`fk_partidosEquipos1`) -> `Equipos(Codigo)` (`ON UPDATE CASCADE ON DELETE RESTRICT`) |
| `Equipo_visitante` | `char(5)` | `NOT NULL`, **FK** (`fk_partidosEquipos2`) -> `Equipos(Codigo)` (`ON UPDATE CASCADE ON DELETE RESTRICT`) |

### Tabla `Jugadores`

| Columna | Tipo | Restricciones / Descripción |
| :--- | :--- | :--- |
| `Codigo` | `char(5)` | **PK** (`pk_jugadores`). Código identificador del jugador (ej. `J0001`, `J0013`) |
| `Nombre` | `varchar(40)` | `NOT NULL`. Nombre del jugador |
| `Fecha` | `date` | `NOT NULL`. Fecha almacenada en formato `AAAA-MM-DD` |
| `Posicion` | `varchar(15)` | `NOT NULL`, **CHECK** (`ch_Posicion`): `'Portero'`, `'Defensa'`, `'Centrocampista'` o `'Delantero'` |
| `Cod_equipo` | `char(5)` | `NOT NULL`, **FK** (`fk_jugadoresEquipos`) -> `Equipos(Codigo)` (`ON UPDATE CASCADE ON DELETE RESTRICT`) |

### Tabla `Goles`

| Columna | Tipo | Restricciones / Descripción |
| :--- | :--- | :--- |
| `Cod_partido` | `char(4)` | **PK compuesta** (`pk_goles`), **FK** (`fk_golesPartidos`) -> `Partidos(Codigo)` (`ON UPDATE CASCADE ON DELETE CASCADE`) |
| `Minuto` | `TINYINT` | **PK compuesta** (`pk_goles`) junto con `Cod_partido`. Minuto del gol |
| `Descripcion` | `text` | Descripción de la jugada del gol |
| `Cod_jugador` | `char(5)` | `NOT NULL`, **FK** (`fk_golesJugadores`) -> `Jugadores(Codigo)` (`ON UPDATE CASCADE ON DELETE RESTRICT`) |
| `PropiaPuerta` | `boolean` | `NOT NULL`. Indica si fue gol en propia puerta (`0` = `false`, `1` = `true` en SQLite) |

---

## 4. Configuración de conexión a SQLite

En `ConexionMysqlLiga.java` se declaran las constantes `DRIVER` y `CONECTOR` para que todas las clases del paquete utilicen la misma configuración sin duplicarla:

```java
package conexionmysqlliga;

public class ConexionMysqlLiga {

    public static final String DRIVER = "org.sqlite.JDBC";
    public static final String CONECTOR = "jdbc:sqlite:Liga.db";
```

Para abrir la conexión en cada operación JDBC se emplea:

```java
Class.forName(DRIVER);
Connection c = DriverManager.getConnection(CONECTOR);
```

> **Nota:** En SQLite no se pasan usuario ni contraseña en `DriverManager.getConnection(CONECTOR)`. Si el archivo `.db` está en otra carpeta, se debe indicar su ruta en `CONECTOR` (por ejemplo, `"jdbc:sqlite:C:/ruta/a/Liga.db"`).

---

## 5. Notas técnicas y errores resueltos

* **`ClassNotFoundException: com.mysql.cj.jdbc.Driver`:** Se actualizó la configuración para usar `org.sqlite.JDBC` y `jdbc:sqlite:Liga.db`, compilando con *Clean and Build* en NetBeans.
* **Error de sintaxis en `UPDATE` (`unrecognized token: "\"); "`):** Se eliminaron las comillas escapadas y el punto y coma sobrantes dentro de la cadena SQL.
* **Bloqueos en SQLite (`[SQLITE_BUSY]`):** Se cierran explícitamente `ResultSet` y `PreparedStatement` de lectura (`rs.close()`, `ps.close()`) antes de abrir y ejecutar sentencias `UPDATE` o `DELETE`.
* **Clave primaria compuesta en `Goles` (`(cod_partido, minuto)`):** Al existir varios goles en un mismo partido (por ejemplo, en `J242`), se listan todos con `while (rs.next())` y se filtra por `WHERE cod_partido = ? AND minuto = ?` al modificar o eliminar.
* **Representación de booleanos (`0` / `1` vs `false` / `true`):** SQLite guarda valores booleanos como `0` y `1`; al leer con `rs.getBoolean(...)` en lugar de `rs.getString(...)`, Java los muestra como `false` y `true`.
