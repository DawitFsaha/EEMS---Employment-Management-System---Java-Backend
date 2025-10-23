package service;

import model.*;
import repository.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class EmployeeManagementService {
    
    private final EmployeeRepository employeeRepository;
    private final DepartmentRepository departmentRepository;
    private final ProjectRepository projectRepository;
    private final ClientRepository clientRepository;
    private final EmployeeProjectRepository employeeProjectRepository;

    public EmployeeManagementService() {
        this.employeeRepository = new EmployeeRepository();
        this.departmentRepository = new DepartmentRepository();
        this.projectRepository = new ProjectRepository();
        this.clientRepository = new ClientRepository();
        this.employeeProjectRepository = new EmployeeProjectRepository();
    }

    public BigDecimal calculateProjectHRCost(int projectId) throws SQLException {
        Optional<Project> projectOpt = projectRepository.findById(projectId);
        if (!projectOpt.isPresent()) {
            throw new IllegalArgumentException("Project not found with ID: " + projectId);
        }
        
        Project project = projectOpt.get();
        long monthsBetween = ChronoUnit.MONTHS.between(
            project.getStartDate().withDayOfMonth(1),
            project.getEndDate().withDayOfMonth(1)
        ) + 1;

        return employeeProjectRepository.findByProjectId(projectId).stream()
            .map(assignment -> {
                try {
                    Optional<Employee> empOpt = employeeRepository.findById(assignment.getEmployeeId());
                    if (empOpt.isPresent()) {
                        Employee employee = empOpt.get();
                        BigDecimal monthlySalary = employee.getSalary().divide(BigDecimal.valueOf(12), 2, RoundingMode.HALF_UP);
                        BigDecimal allocationFactor = assignment.getAllocationPercentage().divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
                        return monthlySalary.multiply(BigDecimal.valueOf(monthsBetween)).multiply(allocationFactor);
                    }
                    return BigDecimal.ZERO;
                } catch (SQLException e) {
                    throw new RuntimeException(e);
                }
            })
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public List<Project> getProjectsByDepartment(int departmentId, String sortBy) throws SQLException {
        Optional<Department> departmentOpt = departmentRepository.findById(departmentId);
        if (!departmentOpt.isPresent()) {
            throw new IllegalArgumentException("Department not found with ID: " + departmentId);
        }

        return projectRepository.findActiveByDepartmentId(departmentId, sortBy);
    }

    public List<Client> findClientsByUpcomingProjectDeadline(int daysUntilDeadline) throws SQLException {
        if (daysUntilDeadline < 0) {
            throw new IllegalArgumentException("Days until deadline cannot be negative");
        }

        return clientRepository.findByUpcomingProjectDeadline(daysUntilDeadline);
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

    public Department createDepartment(Department department) throws SQLException {
        if (department.getName() == null || department.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Department name cannot be empty");
        }
        if (department.getAnnualBudget() == null || department.getAnnualBudget().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Annual budget must be positive");
        }

        return departmentRepository.create(department);
    }

    public Project createProject(Project project) throws SQLException {
        if (project.getName() == null || project.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Project name cannot be empty");
        }
        if (project.getBudget() == null || project.getBudget().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Project budget must be positive");
        }
        if (project.getStartDate() == null || project.getEndDate() == null) {
            throw new IllegalArgumentException("Start date and end date cannot be null");
        }
        if (project.getStartDate().isAfter(project.getEndDate())) {
            throw new IllegalArgumentException("Start date cannot be after end date");
        }

        return projectRepository.create(project);
    }

    public Client createClient(Client client) throws SQLException {
        if (client.getName() == null || client.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Client name cannot be empty");
        }
        if (client.getContactPersonName() == null || client.getContactPersonName().trim().isEmpty()) {
            throw new IllegalArgumentException("Contact person name cannot be empty");
        }

        return clientRepository.create(client);
    }
}