package eus.birt.dam;

import java.sql.*;

public class EventosEjercicio1 {

    public static void main(String[] args) {
        String url = "jdbc:mysql://localhost:3306/dbeventos";
        String user = "root"; 
        String password = "secret"; 

        String query = "SELECT e.nombre_evento AS evento, " +
                        "u.nombre AS ubicacion, " +
                        "u.direccion, " +
                        "COUNT(ae.dni) AS asistentes_actuales " +
                        "FROM eventos e " +
                        "JOIN ubicaciones u ON e.id_ubicacion = u.id_ubicacion " +
                        "LEFT JOIN asistentes_eventos ae ON e.id_evento = ae.id_evento " +
                        "GROUP BY e.id_evento, e.nombre_evento, u.nombre, u.direccion " +
                        "ORDER BY e.nombre_evento;";

        try (Connection conn = DriverManager.getConnection(url, user, password);//conectar a la BBDD
             Statement stmt = conn.createStatement();//para sentencias SQL simples
             ResultSet rs = stmt.executeQuery(query)) {//try-with-resesorces para cerrar los tres al terminar 
            
            System.out.printf("%-30s %-25s %-30s %-10s%n", "Evento", "Ubicación", "Dirección", "Asistentes");
            System.out.println("-----------------------------------------------------------------------------------------------");


            while (rs.next()) {//recorriendo fila a fila del Resulset
                String evento = rs.getString("evento");//tomando el String que haya en la columna evento
                int asistentes = rs.getInt("asistentes_actuales");
                String ubicacion = rs.getString("ubicacion");
                String direccion = rs.getString("direccion");

                System.out.printf("%-30s %-25s %-30s %-10d%n", evento, ubicacion, direccion, asistentes);
            }

        } catch (SQLException e) {
            System.err.println("Error de conexión o consulta: " + e.getMessage());
        }
    }
}
