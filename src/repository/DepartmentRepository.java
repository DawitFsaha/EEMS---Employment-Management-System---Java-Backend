package repository;

import model.Department;
import util.DatabaseConnection;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.Optional;

public class DepartmentRepository {

    public Department create(Department department) throws SQLException {
        String sql = "INSERT INTO Department (name, location, annual_budget) VALUES (?, ?, ?) RETURNING department_id";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, department.getName());
            stmt.setString(2, department.getLocation());
            stmt.setBigDecimal(3, department.getAnnualBudget());
            
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                department.setDepartmentId(rs.getInt("department_id"));
                return department;
            }
        }
        return null;
    }

    public Optional<Department> findById(int departmentId) throws SQLException {
        String sql = "SELECT * FROM Department WHERE department_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, departmentId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return Optional.of(mapResultSetToDepartment(rs));
            }
        }
        return Optional.empty();
    }

    public List<Department> findAll() throws SQLException {
        String sql = "SELECT * FROM Department ORDER BY department_id";
        List<Department> departments = new ArrayList<>();
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                departments.add(mapResultSetToDepartment(rs));
            }
        }
        return departments;
    }

    public List<Department> findByBudgetRange(BigDecimal minBudget, BigDecimal maxBudget) throws SQLException {
        return findAll().stream()
            .filter(dept -> dept.getAnnualBudget().compareTo(minBudget) >= 0 && 
                           dept.getAnnualBudget().compareTo(maxBudget) <= 0)
            .collect(Collectors.toList());
    }

    public List<Department> findByLocation(String location) throws SQLException {
        return findAll().stream()
            .filter(dept -> dept.getLocation().toLowerCase().contains(location.toLowerCase()))
            .collect(Collectors.toList());
    }

    public boolean update(Department department) throws SQLException {
        String sql = "UPDATE Department SET name = ?, location = ?, annual_budget = ? WHERE department_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, department.getName());
            stmt.setString(2, department.getLocation());
            stmt.setBigDecimal(3, department.getAnnualBudget());
            stmt.setInt(4, department.getDepartmentId());
            
            return stmt.executeUpdate() > 0;
        }
    }

    public boolean delete(int departmentId) throws SQLException {
        String checkEmployeeSql = "SELECT COUNT(*) FROM Employee WHERE department_id = ?";
        String deleteSql = "DELETE FROM Department WHERE department_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection()) {
            try (PreparedStatement checkStmt = conn.prepareStatement(checkEmployeeSql)) {
                checkStmt.setInt(1, departmentId);
                ResultSet rs = checkStmt.executeQuery();
                
                if (rs.next() && rs.getInt(1) > 0) {
                    throw new SQLException("Cannot delete department with existing employees. Transfer employees first.");
                }
            }
            
            try (PreparedStatement deleteStmt = conn.prepareStatement(deleteSql)) {
                deleteStmt.setInt(1, departmentId);
                return deleteStmt.executeUpdate() > 0;
            }
        }
    }

    private Department mapResultSetToDepartment(ResultSet rs) throws SQLException {
        return new Department(
            rs.getInt("department_id"),
            rs.getString("name"),
            rs.getString("location"),
            rs.getBigDecimal("annual_budget")
        );
    }
}