/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package conexionmysqlliga;

import static conexionmysqlliga.ConexionMysqlLiga.CONECTOR;
import static conexionmysqlliga.ConexionMysqlLiga.DRIVER;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

/**
 *
 * @author Angela Jimenez Rubio
 */
public class eliminarGol {

    public static void ejecutar(Scanner sc) {
        sc.nextLine();

        System.out.println("Introduce el código del partido del gol a eliminar: ");
        String codPBuscado = sc.nextLine();

        try {
            Class.forName(DRIVER);
            Connection c = DriverManager.getConnection(CONECTOR);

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
            System.getLogger(eliminarGol.class.getName()).log(System.Logger.Level.ERROR, (String) null, e);
        } catch (SQLException ex) {
            System.out.println("Hubo problemas con la base de datos:");
            System.out.println("Mensaje:\t" + ex.getMessage());
            System.out.println("Estado SQL:\t" + ex.getSQLState());
            System.out.println("Codigo Error:\t" + ex.getErrorCode());
        }
    }
}
