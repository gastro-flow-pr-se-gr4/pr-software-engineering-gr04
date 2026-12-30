package at.gastroflow.backend.dao;

import at.gastroflow.backend.database.DatabaseConnection;
import at.gastroflow.backend.model.Reservation;
import at.gastroflow.backend.model.ReservationStatus;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class ReservationDAO {

    public List<Reservation> findAll() throws SQLException {
        List<Reservation> reservations = new ArrayList<>();
        String sql = "SELECT * FROM reservations ORDER BY start_time";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql);
             ResultSet result = preparedStatement.executeQuery()) {

            while (result.next()) {
                Reservation reservation = new Reservation(
                        result.getObject("id", UUID.class),
                        result.getInt("table_number"),
                        result.getString("guest_name"),
                        result.getString("phone"),
                        result.getString("email"),
                        result.getInt("guests"),
                        result.getObject("start_time", LocalDateTime.class),
                        result.getObject("end_time", LocalDateTime.class),
                        ReservationStatus.valueOf(result.getString("status")),
                        result.getString("notes")
                );
                reservations.add(reservation);
            }
        }
        return reservations;
    }

    public Reservation findById(UUID id) throws SQLException {
        String sql = "SELECT * FROM reservations WHERE id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {

            preparedStatement.setObject(1, id);

            try (ResultSet result = preparedStatement.executeQuery()) {
                if (result.next()) {
                    return new Reservation(
                            result.getObject("id", UUID.class),
                            result.getInt("table_number"),
                            result.getString("guest_name"),
                            result.getString("phone"),
                            result.getString("email"),
                            result.getInt("guests"),
                            result.getObject("start_time", LocalDateTime.class),
                            result.getObject("end_time", LocalDateTime.class),
                            ReservationStatus.valueOf(result.getString("status")),
                            result.getString("notes")
                    );
                }
            }
        }
        return null;
    }

    public void save(Reservation reservation) throws SQLException {
        String sql = "INSERT INTO reservations " +
                "(id, table_number, guest_name, phone, email, guests, start_time, end_time, status, notes) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {

            preparedStatement.setObject(1, reservation.getId());
            preparedStatement.setInt(2, reservation.getTableNumber());
            preparedStatement.setString(3, reservation.getGuestName());
            preparedStatement.setString(4, reservation.getPhone());
            preparedStatement.setString(5, reservation.getEmail());
            preparedStatement.setInt(6, reservation.getGuests());
            preparedStatement.setObject(7, reservation.getStartTime());
            preparedStatement.setObject(8, reservation.getEndTime());
            preparedStatement.setString(9, reservation.getStatus().name());
            preparedStatement.setString(10, reservation.getNotes());
            preparedStatement.executeUpdate();
        }
    }

    public void update(Reservation reservation) throws SQLException {
        String sql = "UPDATE reservations SET " +
                "table_number = ?, guest_name = ?, phone = ?, email = ?, " +
                "guests = ?, start_time = ?, end_time = ?, status = ?, notes = ? " +
                "WHERE id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {

            preparedStatement.setInt(1, reservation.getTableNumber());
            preparedStatement.setString(2, reservation.getGuestName());
            preparedStatement.setString(3, reservation.getPhone());
            preparedStatement.setString(4, reservation.getEmail());
            preparedStatement.setInt(5, reservation.getGuests());
            preparedStatement.setObject(6, reservation.getStartTime());
            preparedStatement.setObject(7, reservation.getEndTime());
            preparedStatement.setString(8, reservation.getStatus().name());
            preparedStatement.setString(9, reservation.getNotes());
            preparedStatement.setObject(10, reservation.getId());
            preparedStatement.executeUpdate();
        }
    }

    public void createTables() throws SQLException {
        try (InputStream input = ReservationDAO.class.getResourceAsStream("/db/reservations.sql")) {
            if (input == null) {
                throw new SQLException("SQL-Datei nicht gefunden!");
            }
            byte[] data = input.readAllBytes();
            String sql = new String(data, StandardCharsets.UTF_8);

            try (Connection connection = DatabaseConnection.getConnection();
                 Statement statement = connection.createStatement()) {
                statement.execute(sql);
            }
        } catch (IOException e) {
            throw new SQLException("SQL-Datei konnte nicht gelesen werden!", e);
        }
    }

    public void delete(UUID id) throws SQLException {
        String sql = "DELETE FROM reservations WHERE id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setObject(1, id);
            preparedStatement.executeUpdate();
        }
    }
}
