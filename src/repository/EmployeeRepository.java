package repository;

import model.Employee;
import util.DatabaseConnection;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class EmployeeRepository {

    public Employee create(Employee employee) throws SQLException {
        String sql = "INSERT INTO Employee (full_name, title, hire_date, salary, department_id) VALUES (?, ?, ?, ?, ?) RETURNING employee_id";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, employee.getFullName());
            stmt.setString(2, employee.getTitle());
            stmt.setDate(3, Date.valueOf(employee.getHireDate()));
            stmt.setBigDecimal(4, employee.getSalary());
            stmt.setInt(5, employee.getDepartmentId());
            
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                employee.setEmployeeId(rs.getInt("employee_id"));
                return employee;
            }
        }
        return null;
    }

    public Optional<Employee> findById(int employeeId) throws SQLException {
        String sql = "SELECT * FROM Employee WHERE employee_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, employeeId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return Optional.of(mapResultSetToEmployee(rs));
            }
        }
        return Optional.empty();
    }

    public List<Employee> findAll() throws SQLException {
        String sql = "SELECT * FROM Employee ORDER BY employee_id";
        List<Employee> employees = new ArrayList<>();
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                employees.add(mapResultSetToEmployee(rs));
            }
        }
        return employees;
    }

    public List<Employee> findByDepartmentId(int departmentId) throws SQLException {
        String sql = "SELECT * FROM Employee WHERE department_id = ? ORDER BY employee_id";
        List<Employee> employees = new ArrayList<>();
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, departmentId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                employees.add(mapResultSetToEmployee(rs));
            }
        }
        return employees;
    }

    public List<Employee> findByProjectId(int projectId) throws SQLException {
        String sql = "SELECT e.* FROM Employee e " +
                    "JOIN Employee_Project ep ON e.employee_id = ep.employee_id " +
                    "WHERE ep.project_id = ? ORDER BY e.employee_id";
        List<Employee> employees = new ArrayList<>();
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, projectId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                employees.add(mapResultSetToEmployee(rs));
            }
        }
        return employees;
    }

    public boolean update(Employee employee) throws SQLException {
        String sql = "UPDATE Employee SET full_name = ?, title = ?, hire_date = ?, salary = ?, department_id = ? WHERE employee_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, employee.getFullName());
            stmt.setString(2, employee.getTitle());
            stmt.setDate(3, Date.valueOf(employee.getHireDate()));
            stmt.setBigDecimal(4, employee.getSalary());
            stmt.setInt(5, employee.getDepartmentId());
            stmt.setInt(6, employee.getEmployeeId());
            
            return stmt.executeUpdate() > 0;
        }
    }

    public boolean delete(int employeeId) throws SQLException {
        String sql = "DELETE FROM Employee WHERE employee_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, employeeId);
            return stmt.executeUpdate() > 0;
        }
    }

    public List<Employee> findBySalaryRange(BigDecimal minSalary, BigDecimal maxSalary) throws SQLException {
        return findAll().stream()
            .filter(emp -> emp.getSalary().compareTo(minSalary) >= 0 && 
                          emp.getSalary().compareTo(maxSalary) <= 0)
            .collect(Collectors.toList());
    }

    public List<Employee> findByTitle(String title) throws SQLException {
        return findAll().stream()
            .filter(emp -> emp.getTitle().toLowerCase().contains(title.toLowerCase()))
            .collect(Collectors.toList());
    }

    public List<Employee> findByHireDateAfter(LocalDate date) throws SQLException {
        return findAll().stream()
            .filter(emp -> emp.getHireDate().isAfter(date))
            .collect(Collectors.toList());
    }

    public BigDecimal getTotalSalaryByDepartment(int departmentId) throws SQLException {
        return findByDepartmentId(departmentId).stream()
            .map(Employee::getSalary)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private Employee mapResultSetToEmployee(ResultSet rs) throws SQLException {
        return new Employee(
            rs.getInt("employee_id"),
            rs.getString("full_name"),
            rs.getString("title"),
            rs.getDate("hire_date").toLocalDate(),
            rs.getBigDecimal("salary"),
            rs.getInt("department_id")
        );
    }
}