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

    public static final String DRIVER = "com.mysql.cj.jdbc.Driver";
    public static final String CONECTOR = "jdbc:mysql://localhost/Liga?useSSL=FALSE";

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

                    PreparedStatement psActualizar = c.prepareStatement("UPDATE jugadores SET codigo = ?, nombre = ?, fecha =  ?, posicion = ?, cod_equipo=? where codigo = ?\"); ");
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
        
    }
}
