package eus.birt.dam;

import java.sql.*;
import java.util.Scanner;

public class ConsultaAsistentesEjercicio4Procedure {

    public static void main(String[] args) {

        String url = "jdbc:mysql://localhost:3306/dbeventos";
        String user = "root";
        String password = "secret";

        try (Connection conn = DriverManager.getConnection(url, user, password);
             Scanner sc = new Scanner(System.in)) {

            // Mostrar eventos
            mostrarEventos(conn);

            // Pedir ID del evento
            System.out.print("Introduce el ID del evento para consultar la cantidad de asistentes: ");
            int idEvento = Integer.parseInt(sc.nextLine());

            // Llamada al procedure
            String sql = "{call obtener_numero_asistentes(?, ?)}";
            try (CallableStatement cs = conn.prepareCall(sql)) {

                cs.setInt(1, idEvento);            // parámetro de entrada
                cs.registerOutParameter(2, Types.INTEGER); // parámetro de salida

                cs.execute();

                int numAsistentes = cs.getInt(2);
                System.out.println("Número de asistentes al evento seleccionado: " + numAsistentes);
            }

        } catch (SQLException e) {
            System.err.println("Error de conexión o consulta: " + e.getMessage());
        }
    }

    private static void mostrarEventos(Connection conn) throws SQLException {
        String sql = "SELECT id_evento, nombre_evento FROM eventos ORDER BY id_evento";
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            System.out.println("\nEventos disponibles:");
            while (rs.next()) {
                int id = rs.getInt("id_evento");
                String nombre = rs.getString("nombre_evento");
                System.out.printf("%d - %s%n", id, nombre);
            }
        }
    }
}

