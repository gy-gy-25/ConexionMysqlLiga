/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package conexionmysqlliga;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Scanner;
import java.sql.PreparedStatement;

/**
 *
 * @author Angela's-PC
 */
public class ConexionMysqlLiga {

    private static final String DRIVER = "com.mysql.cj.jdbc.Driver";
    private static final String CONECTOR = "jdbc:mysql://localhost/liga?useSSL=false&serverTimezone=Europe/Madrid";

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int opcion = -1;
        do {
            System.out.println("\n --- MENÚ ---");
            System.out.println("1. Listar Jugadores");
            System.out.println("2. Nuevo Jugador");
            System.out.println("3. Modificar Juagdor");
            System.out.println("4. Eliminar Jugador");

            System.out.println("5. Listado de goles");
            System.out.println("6. Nuevo gol");
            System.out.println("7. Modificar gol");
            System.out.println("8. Borrar gol");
            System.out.println("9. Listado de goles de un jugador");
            System.out.println("0. Salir");
            System.out.println("Elige una opción: ");
            opcion = sc.nextInt();

            switch (opcion) {
                case 1 ->
                    listar();
                case 2 ->
                    nuevo(sc);
                case 3 ->
                    modificar(sc);
                case 4 ->
                    eliminar(sc);
                case 5 ->
                    listargoles();
                case 6 ->
                    nuevoGol(sc);
                case 7 ->
                    modificarGol(sc);
                case 8 ->
                    eliminarGol(sc);
                case 9 ->
                    listarGolesXJugador(sc);
                case 0 -> {
                    System.out.println("Bye bye compañero.");
                }
                default -> {
                    System.out.println("Opción no válida. Prueba otra vez, por favor.");
                }
            }

        } while (opcion != 0);
    }

    private static void listar() {
        try {
            // Cargar el driver
            Class.forName(DRIVER);

            // Establecer la conexión con la BD
            Connection c = DriverManager.getConnection(CONECTOR, "root", "root");

            // Preparar la consulta
            Statement s = c.createStatement();
            ResultSet r = s.executeQuery("SELECT * FROM Jugadores");

            // Recorremos la respuesta para visualizar cada fila
            while (r.next()) {
                System.out.println(r.getString("codigo") + " | " + r.getString("nombre") + " | " + r.getString("fecha") + " | "
                        + r.getString("posicion") + " | " + r.getString("cod_equipo"));
            }

            r.close();
            s.close();
            c.close();

        } catch (ClassNotFoundException cnfE) {
            cnfE.printStackTrace();
        } catch (SQLException sqlE) {
            System.err.println("\nHubo problemas con la base de datos:");
            System.err.println("Mensaje:\t" + sqlE.getMessage());
            System.err.println("Estado SQL:\t" + sqlE.getSQLState());
            System.err.println("Codigo Error:\t" + sqlE.getErrorCode());
        }
    }

    private static void nuevo(Scanner sc) {
        String codigo, nombre, posicion, cod_equipo, fecha;
        Connection c;
        PreparedStatement ps;
        sc.nextLine();

        System.out.println("Introduce un código del jugador: ");
        codigo = sc.nextLine();
        System.out.println("Introduce un nombre del jugador: ");
        nombre = sc.nextLine();
        System.out.println("Introduce una posición del jugador: ");
        posicion = sc.nextLine();
        System.out.println("Introduce una fecha de alta del jugador: ");
        fecha = sc.nextLine();
        System.out.println("Introduce un código del equipo del jugador: ");
        cod_equipo = sc.nextLine();

        try {
            // Cargar el driver
            Class.forName(DRIVER);

            // Establecer la conexión con la BD
            c = DriverManager.getConnection(CONECTOR, "root", "root");
            ps = c.prepareStatement("INSERT INTO jugadores (codigo,nombre,fecha,posicion,cod_equipo) VALUES (?,?,?,?,?)");
            ps.setString(1, codigo);
            ps.setString(2, nombre);
            ps.setString(3, fecha);
            ps.setString(4, posicion);
            ps.setString(5, cod_equipo);
            ps.executeUpdate();
            System.out.println("Insertado correctamente");
            ps.close();
            c.close();

        } catch (ClassNotFoundException ex) {
            System.getLogger(ConexionMysqlLiga.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        } catch (SQLException ex) {
            System.out.println("Hubo problemas con la base de datos:");
            System.out.println("Mensaje:\t" + ex.getMessage());
            System.out.println("Estado SQL:\t" + ex.getSQLState());
            System.out.println("Codigo Error:\t" + ex.getErrorCode());
        }

    }

    private static void modificar(Scanner sc) {
        String cod, nom, pos, cod_equi, fech;  // nuevos datos
        sc.nextLine();

        System.out.println("Introduce el codigo del jugador a modificar: ");
        String codJ = sc.nextLine();

        try {
            Class.forName(DRIVER);
            Connection c = DriverManager.getConnection(CONECTOR, "root", "root");
            PreparedStatement ps = c.prepareStatement("SELECT * FROM jugadores WHERE codigo = ?");
            ps.setString(1, codJ);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                System.out.println(rs.getString("codigo") + " | " + rs.getString("nombre") + " | " + rs.getString("fecha") + " | "
                        + rs.getString("posicion") + " | " + rs.getString("cod_equipo"));
                char respu;
                System.out.println("¿Estás seguro? (s/n): ");
                respu = sc.next().toLowerCase().charAt(0);

                if (respu == 's') {
                    sc.nextLine();
                    System.out.println("Dime nuevo codigo del jugador: ");
                    cod = sc.nextLine();
                    System.out.println("Dime nuevo nombre del jugador: ");
                    nom = sc.nextLine();
                    System.out.println("Dime nueva posición del jugador: ");
                    pos = sc.nextLine();
                    System.out.println("Dime nuevo codigo del equipo del jugador: ");
                    cod_equi = sc.nextLine();
                    System.out.println("Dime nueva fecha de jugador: ");
                    fech = sc.nextLine();

                    PreparedStatement psActualizar = c.prepareStatement("UPDATE jugadores SET codigo = ?, nombre = ?, fecha =  ?, posicion = ?, cod_equipo=? where codigo = ?");
                    psActualizar.setString(1, cod);
                    psActualizar.setString(2, nom);
                    psActualizar.setString(3, fech);
                    psActualizar.setString(4, pos);
                    psActualizar.setString(5, cod_equi);
                    psActualizar.setString(6, codJ);

                    int filasAfectadas = psActualizar.executeUpdate();
                    if (filasAfectadas > 0) {
                        System.out.println("Jugador actualizado correctamente");
                    }

                    psActualizar.close();
                }
            } else {
                System.out.println("No hay ningun jugador con ese código");
            }

        } catch (ClassNotFoundException e) {
            System.getLogger(ConexionMysqlLiga.class.getName()).log(System.Logger.Level.ERROR, (String) null, e);
        } catch (SQLException ex) {
            System.out.println("Hubo problemas con la base de datos:");
            System.out.println("Mensaje:\t" + ex.getMessage());
            System.out.println("Estado SQL:\t" + ex.getSQLState());
            System.out.println("Codigo Error:\t" + ex.getErrorCode());
        }
    }

    private static void eliminar(Scanner sc) {
        sc.nextLine();  // Limpiar buffer
        System.out.println("Introduce el código del jugador a eliminar: ");
        String codJ = sc.nextLine();

        try {
            Class.forName(DRIVER);
            Connection c = DriverManager.getConnection(CONECTOR, "root", "root");

            PreparedStatement psBuscar = c.prepareStatement("SELECT * FROM jugadores WHERE codigo = ?");
            psBuscar.setString(1, codJ);
            ResultSet rs = psBuscar.executeQuery();

            if (rs.next()) {
                System.out.println(rs.getString("codigo") + " | " + rs.getString("nombre") + " | "
                        + rs.getString("fecha") + " | " + rs.getString("posicion") + " | "
                        + rs.getString("cod_equipo"));

                System.out.println("¿Estás seguro de que quieres eliminarlo? (s/n): ");
                char respu = sc.next().toLowerCase().charAt(0);

                // Cerramos el ResultSet y el PreparedStatement de búsqueda antes de borrar
                rs.close();
                psBuscar.close();

                if (respu == 's') {
                    PreparedStatement psEliminar = c.prepareStatement("DELETE FROM jugadores WHERE codigo = ?");
                    psEliminar.setString(1, codJ);

                    int filasAfectadas = psEliminar.executeUpdate();
                    if (filasAfectadas > 0) {
                        System.out.println("Jugador eliminado correctamente");
                    }

                    psEliminar.close();
                } else {
                    System.out.println("Eliminación cancelada");
                }
            } else {
                System.out.println("No hay ningún jugador con ese código");
                rs.close();
                psBuscar.close();
            }

            c.close();

        } catch (ClassNotFoundException e) {
            System.getLogger(ConexionMysqlLiga.class.getName()).log(System.Logger.Level.ERROR, (String) null, e);
        } catch (SQLException ex) {
            System.out.println("Hubo problemas con la base de datos:");
            System.out.println("Mensaje:\t" + ex.getMessage());
            System.out.println("Estado SQL:\t" + ex.getSQLState());
            System.out.println("Codigo Error:\t" + ex.getErrorCode());
        }
    }

    private static void listargoles() {
        try {
            // Cargar el driver
            Class.forName(DRIVER);

            // Establecer la conexión con la BD
            Connection c = DriverManager.getConnection(CONECTOR, "root", "root");

            // Preparar la consulta
            Statement s = c.createStatement();
            ResultSet r = s.executeQuery("SELECT * FROM Goles");

            // Recorremos la respuesta para visualizar cada fila
            while (r.next()) {
                System.out.println(r.getString("cod_partido") + " | " + r.getString("minuto") + " | " + r.getString("descripcion") + " | "
                        + r.getString("cod_jugador") + " | " + r.getBoolean("propiaPuerta"));
            }

            r.close();
            s.close();
            c.close();

        } catch (ClassNotFoundException cnfE) {
            cnfE.printStackTrace();
        } catch (SQLException sqlE) {
            System.err.println("\nHubo problemas con la base de datos:");
            System.err.println("Mensaje:\t" + sqlE.getMessage());
            System.err.println("Estado SQL:\t" + sqlE.getSQLState());
            System.err.println("Codigo Error:\t" + sqlE.getErrorCode());
        }
    }

    private static void nuevoGol(Scanner sc) {
        String cod_partido, descripcion, cod_jugador;
        int minuto;
        boolean propiaPuerta;
        Connection c;
        PreparedStatement ps;
        sc.nextLine();

        System.out.println("Introduce un código del partido: ");
        cod_partido = sc.nextLine();
        System.out.println("Introduce el minuto del gol: ");
        minuto = sc.nextInt();
        sc.nextLine();
        System.out.println("Introduce la descripción del jugador: ");
        descripcion = sc.nextLine();
        System.out.println("Introduce un código de jugador: ");
        cod_jugador = sc.nextLine();
        System.out.println("Introduce si fue en propia puerta (true para si/ false para no): ");
        propiaPuerta = sc.nextBoolean();
        sc.nextLine();

        try {
            // Cargar el driver
            Class.forName(DRIVER);

            // Establecer la conexión con la BD
            c = DriverManager.getConnection(CONECTOR, "root", "root");
            ps = c.prepareStatement("INSERT INTO goles (cod_partido,minuto,descripcion,cod_jugador,propiaPuerta) VALUES (?,?,?,?,?)");
            ps.setString(1, cod_partido);
            ps.setInt(2, minuto);
            ps.setString(3, descripcion);
            ps.setString(4, cod_jugador);
            ps.setBoolean(5, propiaPuerta);
            ps.executeUpdate();
            System.out.println("Insertado correctamente");
            ps.close();
            c.close();

        } catch (ClassNotFoundException ex) {
            System.getLogger(ConexionMysqlLiga.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        } catch (SQLException ex) {
            System.out.println("Hubo problemas con la base de datos:");
            System.out.println("Mensaje:\t" + ex.getMessage());
            System.out.println("Estado SQL:\t" + ex.getSQLState());
            System.out.println("Codigo Error:\t" + ex.getErrorCode());
        }

    }

    private static void modificarGol(Scanner sc) {
        sc.nextLine();

        System.out.println("Introduce el codigo del partido a modificar: ");
        String codPBuscado = sc.nextLine();

        try {
            Class.forName(DRIVER);
            Connection c = DriverManager.getConnection(CONECTOR, "root", "root");

            PreparedStatement psBuscar = c.prepareStatement("SELECT * FROM Goles WHERE Cod_partido = ? ORDER BY Minuto");

            psBuscar.setString(1, codPBuscado);
            ResultSet rs = psBuscar.executeQuery();

            boolean hayGoles = false;
            while (rs.next()) {
                hayGoles = true;
                System.out.println(rs.getString("cod_partido") + " | " + rs.getInt("minuto") + " | " + rs.getString("descripcion")
                        + " | " + rs.getString("cod_jugador") + " | " + rs.getBoolean("propiaPuerta"));
            }

            rs.close();
            psBuscar.close();

            if (!hayGoles) {
                System.out.println("No hay goles registrados para ese partido");
                c.close();
                return;
            }

            System.out.println("\nIntroduce el minuto del gol que quieres modificar: ");
            int minutoOriginal = sc.nextInt();
            sc.nextLine();  // Buffer limpio

            PreparedStatement psUno = c.prepareStatement("SELECT * FROM goles WHERE cod_partido = ? AND minuto = ?");
            psUno.setString(1, codPBuscado);
            psUno.setInt(2, minutoOriginal);
            ResultSet rsUno = psUno.executeQuery();

            if (rsUno.next()) {
                System.out.println("Gol seleccionado: " + rsUno.getString("cod_partido") + " | " + rsUno.getInt("minuto") + " | "
                        + rsUno.getString("descripcion") + " | " + rsUno.getString("cod_jugador") + " | " + rsUno.getBoolean("propiaPuerta"));

                System.out.println("¿Estás seguro de que quieres modificarlo? (s/n): ");
                char respu = sc.next().toLowerCase().charAt(0);
                sc.nextLine();

                rsUno.close();
                psUno.close();

                if (respu == 's') {
                    System.out.println("Dime un nuevo código del partido: ");
                    String nuevoCodPart = sc.nextLine();

                    System.out.println("Dime un nuevo minuto del gol: ");
                    int nuevoMin = sc.nextInt();
                    sc.nextLine();

                    System.out.println("Dime una nueva descripción del gol: ");
                    String nuevaDesc = sc.nextLine();

                    System.out.println("Dime un nuevo código del jugador: ");
                    String nuevoCodJug = sc.nextLine();

                    System.out.println("Dime si fue en propia puerta (true para sí / false para no): ");
                    boolean nuevaProPue = sc.nextBoolean();
                    sc.nextLine();

                    PreparedStatement psActualizar = c.prepareStatement("UPDATE Goles SET cod_partido = ?, minuto = ?, descripcion = ?, cod_jugador = ?, propiaPuerta = ? "
                            + "WHERE cod_partido = ? AND minuto = ?");

                    psActualizar.setString(1, nuevoCodPart);
                    psActualizar.setInt(2, nuevoMin);
                    psActualizar.setString(3, nuevaDesc);
                    psActualizar.setString(4, nuevoCodJug);
                    psActualizar.setBoolean(5, nuevaProPue);
                    psActualizar.setString(6, codPBuscado);
                    psActualizar.setInt(7, minutoOriginal);

                    int filasAfectadas = psActualizar.executeUpdate();
                    if (filasAfectadas > 0) {
                        System.out.println("Gol actualizado correctamente");
                    }

                    psActualizar.close();
                } else {
                    System.out.println("Modificación cancelada");
                }
            } else {
                System.out.println("No existe nigún gol en el partido " + codPBuscado + " en el minuto " + minutoOriginal);
                rsUno.close();
                psUno.close();
            }

            c.close();

        } catch (ClassNotFoundException e) {
            System.getLogger(ConexionMysqlLiga.class.getName()).log(System.Logger.Level.ERROR, (String) null, e);
        } catch (SQLException ex) {
            System.out.println("Hubo problemas con la base de datos:");
            System.out.println("Mensaje:\t" + ex.getMessage());
            System.out.println("Estado SQL:\t" + ex.getSQLState());
            System.out.println("Codigo Error:\t" + ex.getErrorCode());
        }
    }

    private static void listarGolesXJugador(Scanner sc) {
        sc.nextLine(); // Limpia el salto de línea pendiente del menú

        System.out.println("Introduce el código del jugador: ");
        String codJ = sc.nextLine();

        try {
            // 1. Cargar driver y conectar
            Class.forName(DRIVER);
            Connection c = DriverManager.getConnection(CONECTOR, "root", "root");

            // 2. Verificar si existe el jugador
            PreparedStatement psJugador = c.prepareStatement("SELECT codigo, nombre FROM jugadores WHERE codigo = ?");
            psJugador.setString(1, codJ);
            ResultSet rsJugador = psJugador.executeQuery();

            if (rsJugador.next()) {
                System.out.println("\nGoles de " + rsJugador.getString("nombre") + " (" + rsJugador.getString("codigo") + "):");

                // 3. Consultar los goles de ese jugador
                // Ajusta el nombre de la tabla y columnas según tu BD (ej. tabla 'goles', columna 'cod_jugador')
                PreparedStatement psGoles = c.prepareStatement("SELECT * FROM goles WHERE cod_jugador = ?");
                psGoles.setString(1, codJ);
                ResultSet rsGoles = psGoles.executeQuery();

                boolean tieneGoles = false;
                while (rsGoles.next()) {
                    tieneGoles = true;
                    // Cambia los nombres de columnas por los de tu tabla de goles
                    System.out.println(rsGoles.getString("cod_partido") + " | " + rsGoles.getString("minuto") + " | " + rsGoles.getString("cod_jugador"));
                }

                if (!tieneGoles) {
                    System.out.println("Este jugador no tiene goles registrados.");
                }

                rsGoles.close();
                psGoles.close();
            } else {
                System.out.println("No hay ningún jugador con ese código");
            }

            // 4. Cerrar recursos
            rsJugador.close();
            psJugador.close();
            c.close();

        } catch (ClassNotFoundException e) {
            System.getLogger(ConexionMysqlLiga.class.getName()).log(System.Logger.Level.ERROR, (String) null, e);
        } catch (SQLException ex) {
            System.out.println("Hubo problemas con la base de datos:");
            System.out.println("Mensaje:\t" + ex.getMessage());
            System.out.println("Estado SQL:\t" + ex.getSQLState());
            System.out.println("Codigo Error:\t" + ex.getErrorCode());
        }
    }

    private static void eliminarGol(Scanner sc) {
        sc.nextLine();

        System.out.println("Introduce el código del partido del gol a eliminar: ");
        String codPBuscado = sc.nextLine();

        try {
            Class.forName(DRIVER);
            Connection c = DriverManager.getConnection(CONECTOR, "root", "root");

            PreparedStatement psBuscar = c.prepareStatement("SELECT * FROM Goles WHERE cod_partido = ? ORDER BY minuto");

            psBuscar.setString(1, codPBuscado);
            ResultSet rs = psBuscar.executeQuery();

            boolean hayGoles = false;
            while (rs.next()) {
                hayGoles = true;
                System.out.println(rs.getString("cod_partido") + " | " + rs.getInt("minuto") + " | " + rs.getString("descripcion")
                        + " | " + rs.getString("cod_jugador") + " | " + rs.getBoolean("propiaPuerta"));
            }

            rs.close();
            psBuscar.close();

            if (!hayGoles) {
                System.out.println("No hay goles registrados para ese partido");
                c.close();
                return;
            }

            System.out.println("\nIntroduce el minuto del gol que quieres eliminar: ");
            int minutoOriginal = sc.nextInt();
            sc.nextLine();

            PreparedStatement psUno = c.prepareStatement("SELECT * FROM Goles WHERE cod_partido = ? AND minuto = ?");
            psUno.setString(1, codPBuscado);
            psUno.setInt(2, minutoOriginal);
            ResultSet rsUno = psUno.executeQuery();

            if (rsUno.next()) {
                System.out.println("Gol seleccionado: " + rsUno.getString("cod_partido") + " | " + rsUno.getInt("minuto") + " | "
                        + rsUno.getString("descripcion") + " | " + rsUno.getString("cod_jugador") + " | " + rsUno.getBoolean("propiaPuerta"));

                System.out.println("¿Estás seguro de que quieres eliminarlo? (s/n): ");
                char respu = sc.next().toLowerCase().charAt(0);
                sc.nextLine();

                rsUno.close();
                psUno.close();

                if (respu == 's') {
                    PreparedStatement psEliminar = c.prepareStatement("DELETE FROM Goles WHERE cod_partido = ? AND minuto = ?");
                    psEliminar.setString(1, codPBuscado);
                    psEliminar.setInt(2, minutoOriginal);

                    int filasAfectadas = psEliminar.executeUpdate();
                    if (filasAfectadas > 0) {
                        System.out.println("Gol eliminado correctamente");
                    }

                    psEliminar.close();
                } else {
                    System.out.println("Eliminación cancelada");
                }
            } else {
                System.out.println("No existe ningún gol en ese partido y minuto");
                rsUno.close();
                psUno.close();
            }

            c.close();

        } catch (ClassNotFoundException e) {
            System.getLogger(ConexionMysqlLiga.class.getName()).log(System.Logger.Level.ERROR, (String) null, e);
        } catch (SQLException ex) {
            System.out.println("Hubo problemas con la base de datos:");
            System.out.println("Mensaje:\t" + ex.getMessage());
            System.out.println("Estado SQL:\t" + ex.getSQLState());
            System.out.println("Codigo Error:\t" + ex.getErrorCode());
        }
    }

}
