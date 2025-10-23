package repository;

import model.EmployeeProject;
import util.DatabaseConnection;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class EmployeeProjectRepository {

    public boolean create(EmployeeProject employeeProject) throws SQLException {
        String sql = "INSERT INTO Employee_Project (employee_id, project_id, allocation_percentage) VALUES (?, ?, ?)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, employeeProject.getEmployeeId());
            stmt.setInt(2, employeeProject.getProjectId());
            stmt.setBigDecimal(3, employeeProject.getAllocationPercentage());
            
            return stmt.executeUpdate() > 0;
        }
    }

    public Optional<EmployeeProject> findByEmployeeAndProject(int employeeId, int projectId) throws SQLException {
        String sql = "SELECT * FROM Employee_Project WHERE employee_id = ? AND project_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, employeeId);
            stmt.setInt(2, projectId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return Optional.of(mapResultSetToEmployeeProject(rs));
            }
        }
        return Optional.empty();
    }

    public List<EmployeeProject> findByEmployeeId(int employeeId) throws SQLException {
        String sql = "SELECT * FROM Employee_Project WHERE employee_id = ?";
        List<EmployeeProject> assignments = new ArrayList<>();
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, employeeId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                assignments.add(mapResultSetToEmployeeProject(rs));
            }
        }
        return assignments;
    }

    public List<EmployeeProject> findByProjectId(int projectId) throws SQLException {
        String sql = "SELECT * FROM Employee_Project WHERE project_id = ?";
        List<EmployeeProject> assignments = new ArrayList<>();
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, projectId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                assignments.add(mapResultSetToEmployeeProject(rs));
            }
        }
        return assignments;
    }

    public boolean update(EmployeeProject employeeProject) throws SQLException {
        String sql = "UPDATE Employee_Project SET allocation_percentage = ? WHERE employee_id = ? AND project_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setBigDecimal(1, employeeProject.getAllocationPercentage());
            stmt.setInt(2, employeeProject.getEmployeeId());
            stmt.setInt(3, employeeProject.getProjectId());
            
            return stmt.executeUpdate() > 0;
        }
    }

    public boolean delete(int employeeId, int projectId) throws SQLException {
        String sql = "DELETE FROM Employee_Project WHERE employee_id = ? AND project_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, employeeId);
            stmt.setInt(2, projectId);
            return stmt.executeUpdate() > 0;
        }
    }

    public List<EmployeeProject> findByAllocationRange(BigDecimal minAllocation, BigDecimal maxAllocation) throws SQLException {
        List<EmployeeProject> allAssignments = new ArrayList<>();
        String sql = "SELECT * FROM Employee_Project";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                allAssignments.add(mapResultSetToEmployeeProject(rs));
            }
        }
        
        return allAssignments.stream()
            .filter(assignment -> assignment.getAllocationPercentage().compareTo(minAllocation) >= 0 && 
                                 assignment.getAllocationPercentage().compareTo(maxAllocation) <= 0)
            .collect(Collectors.toList());
    }

    public BigDecimal getTotalAllocationForEmployee(int employeeId) throws SQLException {
        return findByEmployeeId(employeeId).stream()
            .map(EmployeeProject::getAllocationPercentage)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public long getProjectCountForEmployee(int employeeId) throws SQLException {
        return findByEmployeeId(employeeId).stream().count();
    }

    public List<EmployeeProject> findFullTimeAssignments() throws SQLException {
        List<EmployeeProject> allAssignments = new ArrayList<>();
        String sql = "SELECT * FROM Employee_Project";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                allAssignments.add(mapResultSetToEmployeeProject(rs));
            }
        }
        
        return allAssignments.stream()
            .filter(assignment -> assignment.getAllocationPercentage().compareTo(new BigDecimal("100.00")) == 0)
            .collect(Collectors.toList());
    }

    private EmployeeProject mapResultSetToEmployeeProject(ResultSet rs) throws SQLException {
        return new EmployeeProject(
            rs.getInt("employee_id"),
            rs.getInt("project_id"),
            rs.getBigDecimal("allocation_percentage")
        );
    }
}