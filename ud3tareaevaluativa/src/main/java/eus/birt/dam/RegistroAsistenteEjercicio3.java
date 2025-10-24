package eus.birt.dam;

import java.sql.*;
import java.util.Scanner;
import java.util.regex.Pattern;

public class RegistroAsistenteEjercicio3 {

    public static void main(String[] args) {
        // Datos de conexión a la base de datos MySQL
        String url = "jdbc:mysql://localhost:3306/dbeventos";
        String user = "root";
        String password = "secret";

        Scanner sc = new Scanner(System.in);

        try (Connection conn = DriverManager.getConnection(url, user, password)) {//try-with-resources para liberar la conexion y sentencias al final

            // 1. Pedimos el DNI y validamos el formato
            String dni;
            while (true) {
                System.out.print("Introduce el DNI del asistente (8 números y una letra): ");
                dni = sc.nextLine().toUpperCase();
                if (Pattern.matches("\\d{8}[A-Za-z]", dni)) {
                    break;
                } else {
                    System.out.println("Formato incorrecto. Intenta de nuevo.");
                }
            }

            // 2. Comprobamos si el asistente ya existe y tomamos su nombre
            String nombre;
            if (!existeAsistente(conn, dni)) {
                System.out.print("No se encontró un asistente con el dni proporcionado. Introduce el nombre del asistente: ");
                nombre = sc.nextLine();
                insertarAsistente(conn, dni, nombre);
            } else {
                nombre = nombreAsistente(conn, dni);
            }
            System.out.println("Estás realizando la reserva para: " + nombre);

            // 3. Mostramos el listado de eventos
            mostrarEventos(conn);

            // 4. Pedimos al usuario que seleccione un evento por número
            int idEvento;
            while (true) {
                System.out.print("Selecciona el número del evento al que quieres registrarte: ");
                idEvento = Integer.parseInt(sc.nextLine());
                if (eventoExiste(conn, idEvento)) {
                    break;
                } else {
                    System.out.println("Evento no válido. Intenta de nuevo.");
                }
            }

            // 5. Comprobamos si ya tiene una reserva
            if (reservaDuplicada(conn, idEvento, dni)){
                System.out.println("Ya tenía una reserva previa en este evento.");
            } else {

            // 6. Comprobamos capacidad del evento
                if (eventoLleno(conn, idEvento)) {
                    System.out.println("El evento ha alcanzado su capacidad máxima. No se puede registrar.");
                } else {
                    registrarAsistenteEvento(conn, dni, idEvento);
                    System.out.println(nombre + " se ha registrado para el evento seleccionado");
                }
            }

        } catch (SQLException e) {
            System.err.println("Error de conexión o consulta: " + e.getMessage());
        } 
    }

    private static boolean existeAsistente(Connection conn, String dni) throws SQLException {
        String sql = "SELECT 1 FROM asistentes WHERE dni = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, dni);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private static String nombreAsistente(Connection conn, String dni) throws SQLException {
        String sql = "SELECT nombre FROM asistentes WHERE dni = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, dni);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {  // mueve el cursor a la primera fila
                return rs.getString("nombre");
                } else {
                    return null;
                }
            }
        }
    }

    private static void insertarAsistente(Connection conn, String dni, String nombre) throws SQLException {
        String sql = "INSERT INTO asistentes (dni, nombre) VALUES (?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, dni);
            ps.setString(2, nombre);
            ps.executeUpdate();
        }
    }

    private static void mostrarEventos(Connection conn) throws SQLException {
        String sql = "SELECT id_evento, nombre_evento FROM eventos ORDER BY id_evento";
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            System.out.println("\nListado de eventos:");
            while (rs.next()) {
                System.out.printf("%d - %s%n", rs.getInt("id_evento"), rs.getString("nombre_evento"));
            }
        }
    }

    private static boolean eventoExiste(Connection conn, int idEvento) throws SQLException {
        String sql = "SELECT 1 FROM eventos WHERE id_evento = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idEvento);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private static boolean eventoLleno(Connection conn, int idEvento) throws SQLException {
        String sql = """
            SELECT COUNT(ae.dni) AS asistentes, u.capacidad 
            FROM eventos e
            JOIN ubicaciones u ON e.id_ubicacion = u.id_ubicacion
            LEFT JOIN asistentes_eventos ae ON e.id_evento = ae.id_evento
            WHERE e.id_evento = ?
            GROUP BY u.capacidad
            """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idEvento);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    int asistentes = rs.getInt("asistentes");
                    int capacidad = rs.getInt("capacidad");
                    return asistentes >= capacidad;
                } else {
                    return false;
                }
            }
        }
    }

    private static void registrarAsistenteEvento(Connection conn, String dni, int idEvento) throws SQLException {
        String sql = "INSERT INTO asistentes_eventos (dni, id_evento) VALUES (?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, dni);
            ps.setInt(2, idEvento);
            ps.executeUpdate();
        }
    }

    private static boolean reservaDuplicada(Connection conn, int id_evento, String dni) throws SQLException{
        String sql = "SELECT 1 FROM asistentes_eventos WHERE dni = ? AND id_evento = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, dni);
            ps.setInt(2, id_evento);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next(); // devuelve true si hay al menos un registro
            }
        }
    }
}