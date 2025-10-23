package service;

import model.Employee;
import model.Department;
import repository.EmployeeRepository;
import repository.DepartmentRepository;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class EmployeeService {
    
    private final EmployeeRepository employeeRepository;
    private final DepartmentRepository departmentRepository;

    public EmployeeService() {
        this.employeeRepository = new EmployeeRepository();
        this.departmentRepository = new DepartmentRepository();
    }

    public Employee createEmployee(Employee employee) throws SQLException {
        if (employee.getFullName() == null || employee.getFullName().trim().isEmpty()) {
            throw new IllegalArgumentException("Employee full name cannot be empty");
        }
        if (employee.getSalary() == null || employee.getSalary().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Employee salary must be positive");
        }
        if (employee.getHireDate() == null || employee.getHireDate().isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Hire date cannot be in the future");
        }

        Optional<Department> departmentOpt = departmentRepository.findById(employee.getDepartmentId());
        if (!departmentOpt.isPresent()) {
            throw new IllegalArgumentException("Invalid department ID");
        }

        return employeeRepository.create(employee);
    }

    public Employee getEmployeeById(int employeeId) throws SQLException {
        Optional<Employee> employeeOpt = employeeRepository.findById(employeeId);
        if (!employeeOpt.isPresent()) {
            throw new IllegalArgumentException("Employee not found with ID: " + employeeId);
        }
        return employeeOpt.get();
    }

    public List<Employee> getAllEmployees() throws SQLException {
        return employeeRepository.findAll();
    }

    public List<Employee> getEmployeesByDepartment(int departmentId) throws SQLException {
        return employeeRepository.findByDepartmentId(departmentId);
    }

    public List<Employee> getEmployeesByProject(int projectId) throws SQLException {
        return employeeRepository.findByProjectId(projectId);
    }

    public boolean updateEmployee(Employee employee) throws SQLException {
        if (employee.getEmployeeId() <= 0) {
            throw new IllegalArgumentException("Invalid employee ID");
        }
        
        Optional<Employee> existingEmployeeOpt = employeeRepository.findById(employee.getEmployeeId());
        if (!existingEmployeeOpt.isPresent()) {
            throw new IllegalArgumentException("Employee not found with ID: " + employee.getEmployeeId());
        }
        
        return employeeRepository.update(employee);
    }

    public boolean deleteEmployee(int employeeId) throws SQLException {
        Optional<Employee> employeeOpt = employeeRepository.findById(employeeId);
        if (!employeeOpt.isPresent()) {
            throw new IllegalArgumentException("Employee not found with ID: " + employeeId);
        }
        
        return employeeRepository.delete(employeeId);
    }

    public boolean transferEmployeeToDepartment(int employeeId, int newDepartmentId) throws SQLException {
        Optional<Employee> employeeOpt = employeeRepository.findById(employeeId);
        if (!employeeOpt.isPresent()) {
            throw new IllegalArgumentException("Employee not found with ID: " + employeeId);
        }

        Optional<Department> newDepartmentOpt = departmentRepository.findById(newDepartmentId);
        if (!newDepartmentOpt.isPresent()) {
            throw new IllegalArgumentException("Department not found with ID: " + newDepartmentId);
        }

        Employee employee = employeeOpt.get();
        if (employee.getDepartmentId() == newDepartmentId) {
            throw new IllegalArgumentException("Employee is already in the specified department");
        }

        employee.setDepartmentId(newDepartmentId);
        return employeeRepository.update(employee);
    }

    public boolean performEmployeeTransferDemo() throws SQLException {
        List<Employee> employees = getAllEmployees();
        List<Department> allDepartments = departmentRepository.findAll();
        
        if (employees.size() >= 1 && allDepartments.size() >= 2) {
            Employee employee = employees.get(0);
            Department targetDept = allDepartments.stream()
                .filter(d -> d.getDepartmentId() != employee.getDepartmentId())
                .findFirst()
                .orElse(null);
                
            if (targetDept != null) {
                return transferEmployeeToDepartment(employee.getEmployeeId(), targetDept.getDepartmentId());
            }
        }
        return false;
    }

}