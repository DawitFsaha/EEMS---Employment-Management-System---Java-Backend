package repository;

import model.Project;
import util.DatabaseConnection;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class ProjectRepository {

    public Project create(Project project) throws SQLException {
        String sql = "INSERT INTO Project (name, description, start_date, end_date, budget, status) VALUES (?, ?, ?, ?, ?, ?) RETURNING project_id";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, project.getName());
            stmt.setString(2, project.getDescription());
            stmt.setDate(3, Date.valueOf(project.getStartDate()));
            stmt.setDate(4, Date.valueOf(project.getEndDate()));
            stmt.setBigDecimal(5, project.getBudget());
            stmt.setString(6, project.getStatus());
            
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                project.setProjectId(rs.getInt("project_id"));
                return project;
            }
        }
        return null;
    }

    public Optional<Project> findById(int projectId) throws SQLException {
        String sql = "SELECT * FROM Project WHERE project_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, projectId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return Optional.of(mapResultSetToProject(rs));
            }
        }
        return Optional.empty();
    }

    public List<Project> findAll() throws SQLException {
        String sql = "SELECT * FROM Project ORDER BY project_id";
        List<Project> projects = new ArrayList<>();
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                projects.add(mapResultSetToProject(rs));
            }
        }
        return projects;
    }

    public List<Project> findByDepartmentId(int departmentId) throws SQLException {
        String sql = "SELECT p.* FROM Project p " +
                    "JOIN Department_Project dp ON p.project_id = dp.project_id " +
                    "WHERE dp.department_id = ? ORDER BY p.project_id";
        List<Project> projects = new ArrayList<>();
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, departmentId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                projects.add(mapResultSetToProject(rs));
            }
        }
        return projects;
    }

    public List<Project> findActiveByDepartmentId(int departmentId, String sortBy) throws SQLException {
        String validSortColumns = "project_budget,end_date,name,start_date";
        String sortColumn = validSortColumns.contains(sortBy) ? sortBy : "project_id";
        
        String sql = "SELECT p.* FROM Project p " +
                    "JOIN Department_Project dp ON p.project_id = dp.project_id " +
                    "WHERE dp.department_id = ? AND p.status = 'Active' " +
                    "ORDER BY p." + sortColumn;
        List<Project> projects = new ArrayList<>();
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, departmentId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                projects.add(mapResultSetToProject(rs));
            }
        }
        return projects;
    }

    public List<Project> findByEndDateWithinDays(int daysUntilDeadline) throws SQLException {
        String sql = "SELECT DISTINCT p.* FROM Project p " +
                    "WHERE p.end_date BETWEEN CURRENT_DATE AND CURRENT_DATE + INTERVAL '" + daysUntilDeadline + " days' " +
                    "ORDER BY p.end_date";
        List<Project> projects = new ArrayList<>();
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                projects.add(mapResultSetToProject(rs));
            }
        }
        return projects;
    }

    public boolean update(Project project) throws SQLException {
        String sql = "UPDATE Project SET name = ?, description = ?, start_date = ?, end_date = ?, budget = ?, status = ? WHERE project_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, project.getName());
            stmt.setString(2, project.getDescription());
            stmt.setDate(3, Date.valueOf(project.getStartDate()));
            stmt.setDate(4, Date.valueOf(project.getEndDate()));
            stmt.setBigDecimal(5, project.getBudget());
            stmt.setString(6, project.getStatus());
            stmt.setInt(7, project.getProjectId());
            
            return stmt.executeUpdate() > 0;
        }
    }

    public boolean delete(int projectId) throws SQLException {
        String sql = "DELETE FROM Project WHERE project_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, projectId);
            return stmt.executeUpdate() > 0;
        }
    }

    public List<Project> findByStatus(String status) throws SQLException {
        return findAll().stream()
            .filter(project -> project.getStatus().equalsIgnoreCase(status))
            .collect(Collectors.toList());
    }

    public List<Project> findByBudgetRange(BigDecimal minBudget, BigDecimal maxBudget) throws SQLException {
        return findAll().stream()
            .filter(project -> project.getBudget().compareTo(minBudget) >= 0 && 
                              project.getBudget().compareTo(maxBudget) <= 0)
            .collect(Collectors.toList());
    }

    public List<Project> findByDateRange(LocalDate startDate, LocalDate endDate) throws SQLException {
        return findAll().stream()
            .filter(project -> !project.getStartDate().isBefore(startDate) && 
                              !project.getEndDate().isAfter(endDate))
            .collect(Collectors.toList());
    }

    public List<Project> findActiveProjects() throws SQLException {
        return findAll().stream()
            .filter(project -> "Active".equalsIgnoreCase(project.getStatus()))
            .collect(Collectors.toList());
    }

    public BigDecimal getTotalBudgetByStatus(String status) throws SQLException {
        return findByStatus(status).stream()
            .map(Project::getBudget)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private Project mapResultSetToProject(ResultSet rs) throws SQLException {
        return new Project(
            rs.getInt("project_id"),
            rs.getString("name"),
            rs.getString("description"),
            rs.getDate("start_date").toLocalDate(),
            rs.getDate("end_date").toLocalDate(),
            rs.getBigDecimal("budget"),
            rs.getString("status")
        );
    }
}