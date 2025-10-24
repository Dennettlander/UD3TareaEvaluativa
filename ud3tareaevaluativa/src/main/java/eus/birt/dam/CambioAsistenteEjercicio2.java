package eus.birt.dam;

import java.sql.*;
import java.util.Scanner;

public class CambioAsistenteEjercicio2 {

    public static void main(String[] args) {

        // Datos de conexión a la base de datos MySQL
        String url = "jdbc:mysql://localhost:3306/dbeventos";
        String user = "root";
        String password = "secret";

        Scanner sc = new Scanner(System.in);

        try (Connection conn = DriverManager.getConnection(url, user, password)) {//try-with-resources para liberar la conexion y sentencias al final
            System.out.println("Introduce el DNI del asistente a modificar:");
            String dni = sc.nextLine().trim(); // Leer DNI desde consola

            // 1️⃣ Consultar el nombre actual del asistente
            String sqlSelect = "SELECT nombre FROM asistentes WHERE dni = ?";
            try (PreparedStatement psSelect = conn.prepareStatement(sqlSelect)) {
                psSelect.setString(1, dni);

                try (ResultSet rs = psSelect.executeQuery()) {
                    if (rs.next()) {
                        String nombreActual = rs.getString("nombre");
                        System.out.println("Nombre actual: " + nombreActual);

                        // Pedir nuevo nombre
                        System.out.println("Introduce el nuevo nombre (Enter para no modificar):");
                        String nuevoNombre = sc.nextLine().trim();

                        if (!nuevoNombre.isEmpty()) {
                            // Actualizar nombre solo si se ingresó algo
                            String sqlUpdate = "UPDATE asistentes SET nombre = ? WHERE dni = ?";
                            try (PreparedStatement psUpdate = conn.prepareStatement(sqlUpdate)) {
                                psUpdate.setString(1, nuevoNombre);
                                psUpdate.setString(2, dni);
                                psUpdate.executeUpdate();

                                System.out.println("Nombre actualizado con éxito");
                            }
                        } else {
                            System.out.println("No se ha modificado el nombre.");
                        }

                    } else {
                        System.out.println("No existe ningún asistente con DNI: " + dni);
                    }
                }
            }

        } catch (SQLException e) {
            System.err.println("Error de conexión o consulta: " + e.getMessage());
        } 
    }
}
