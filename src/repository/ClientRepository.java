package repository;

import model.Client;
import util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class ClientRepository {

    public Client create(Client client) throws SQLException {
        String sql = "INSERT INTO Client (name, industry, contact_person_name, contact_phone, contact_email) VALUES (?, ?, ?, ?, ?) RETURNING client_id";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, client.getName());
            stmt.setString(2, client.getIndustry());
            stmt.setString(3, client.getContactPersonName());
            stmt.setString(4, client.getContactPhone());
            stmt.setString(5, client.getContactEmail());
            
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                client.setClientId(rs.getInt("client_id"));
                return client;
            }
        }
        return null;
    }

    public Optional<Client> findById(int clientId) throws SQLException {
        String sql = "SELECT * FROM Client WHERE client_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, clientId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return Optional.of(mapResultSetToClient(rs));
            }
        }
        return Optional.empty();
    }

    public List<Client> findAll() throws SQLException {
        String sql = "SELECT * FROM Client ORDER BY client_id";
        List<Client> clients = new ArrayList<>();
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                clients.add(mapResultSetToClient(rs));
            }
        }
        return clients;
    }

    public List<Client> findByUpcomingProjectDeadline(int daysUntilDeadline) throws SQLException {
        String sql = "SELECT DISTINCT c.* FROM Client c " +
                    "JOIN Client_Project cp ON c.client_id = cp.client_id " +
                    "JOIN Project p ON cp.project_id = p.project_id " +
                    "WHERE p.end_date BETWEEN CURRENT_DATE AND CURRENT_DATE + INTERVAL '" + daysUntilDeadline + " days' " +
                    "ORDER BY c.client_id";
        List<Client> clients = new ArrayList<>();
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                clients.add(mapResultSetToClient(rs));
            }
        }
        return clients;
    }

    public boolean update(Client client) throws SQLException {
        String sql = "UPDATE Client SET name = ?, industry = ?, contact_person_name = ?, contact_phone = ?, contact_email = ? WHERE client_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, client.getName());
            stmt.setString(2, client.getIndustry());
            stmt.setString(3, client.getContactPersonName());
            stmt.setString(4, client.getContactPhone());
            stmt.setString(5, client.getContactEmail());
            stmt.setInt(6, client.getClientId());
            
            return stmt.executeUpdate() > 0;
        }
    }

    public boolean delete(int clientId) throws SQLException {
        String sql = "DELETE FROM Client WHERE client_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, clientId);
            return stmt.executeUpdate() > 0;
        }
    }

    public List<Client> findByIndustry(String industry) throws SQLException {
        return findAll().stream()
            .filter(client -> client.getIndustry().toLowerCase().contains(industry.toLowerCase()))
            .collect(Collectors.toList());
    }

    public List<Client> findByContactName(String contactName) throws SQLException {
        return findAll().stream()
            .filter(client -> client.getContactPersonName().toLowerCase().contains(contactName.toLowerCase()))
            .collect(Collectors.toList());
    }

    public List<Client> findByEmail(String email) throws SQLException {
        return findAll().stream()
            .filter(client -> client.getContactEmail() != null && 
                             client.getContactEmail().toLowerCase().contains(email.toLowerCase()))
            .collect(Collectors.toList());
    }

    public long getClientCountByIndustry(String industry) throws SQLException {
        return findByIndustry(industry).stream().count();
    }

    private Client mapResultSetToClient(ResultSet rs) throws SQLException {
        return new Client(
            rs.getInt("client_id"),
            rs.getString("name"),
            rs.getString("industry"),
            rs.getString("contact_person_name"),
            rs.getString("contact_phone"),
            rs.getString("contact_email")
        );
    }
}