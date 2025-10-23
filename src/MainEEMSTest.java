import controller.*;
import model.*;
import repository.EmployeeProjectRepository;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class MainEEMSTest {
    public static void main(String[] args) {
        System.out.println("=== Employment Management System (EEMS) Test ===\n");
        
        try {
            testCRUDOperations();
            testRequiredBusinessLogicTasks();
        } catch (SQLException e) {
            System.err.println("Database error: " + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void testCRUDOperations() throws SQLException {
        System.out.println("=== Testing CRUD Operations ===");
        
        DepartmentController departmentController = new DepartmentController();
        EmployeeController employeeController = new EmployeeController();
        ProjectController projectController = new ProjectController();
        ClientController clientController = new ClientController();
        EmployeeProjectRepository employeeProjectRepo = new EmployeeProjectRepository();

        // Create test data
        System.out.println("\n1. Creating test data:");
        Department dept1 = departmentController.createDepartment(
            new Department("IT Development", "Building A", new BigDecimal("2000000.00"))
        );
        Department dept2 = departmentController.createDepartment(
            new Department("Quality Assurance", "Building B", new BigDecimal("1500000.00"))
        );
        System.out.println("Created departments: " + dept1.getName() + ", " + dept2.getName());

        Employee emp1 = employeeController.createEmployee(
            new Employee("Alice Johnson", "Senior Developer", LocalDate.of(2020, 1, 15), 
                        new BigDecimal("90000.00"), dept1.getDepartmentId())
        );
        Employee emp2 = employeeController.createEmployee(
            new Employee("Bob Smith", "QA Engineer", LocalDate.of(2021, 3, 10), 
                        new BigDecimal("70000.00"), dept2.getDepartmentId())
        );
        System.out.println("Created employees: " + emp1.getFullName() + ", " + emp2.getFullName());

        Project proj1 = projectController.createProject(
            new Project("Web Application", "Develop new web application", 
                       LocalDate.of(2024, 1, 1), LocalDate.of(2024, 12, 31), 
                       new BigDecimal("500000.00"), "Active")
        );
        System.out.println("Created project: " + proj1.getName());

        Client client1 = clientController.createClient(
            new Client("TechStart Inc", "Technology", "John Doe", "555-0123", "john@techstart.com")
        );
        System.out.println("Created client: " + client1.getName());

        // Assign employee to project
        employeeProjectRepo.create(new EmployeeProject(emp1.getEmployeeId(), proj1.getProjectId(), new BigDecimal("80.00")));
        System.out.println("Assigned employee to project");

        // Test Read operations
        System.out.println("\n2. Testing Read operations:");
        System.out.println("Department by ID: " + departmentController.getDepartmentById(dept1.getDepartmentId()).getName());
        System.out.println("Employee by ID: " + employeeController.getEmployeeById(emp1.getEmployeeId()).getFullName());
        System.out.println("Project by ID: " + projectController.getProjectById(proj1.getProjectId()).getName());
        System.out.println("Client by ID: " + clientController.getClientById(client1.getClientId()).getName());

        // Test Update operations
        System.out.println("\n3. Testing Update operations:");
        emp1.setSalary(new BigDecimal("95000.00"));
        boolean updated = employeeController.updateEmployee(emp1);
        System.out.println("Employee salary updated: " + updated);

        System.out.println("\n=== CRUD Operations Completed ===");
    }

    private static void testRequiredBusinessLogicTasks() throws SQLException {
        System.out.println("\n=== Testing Required Business Logic Tasks ===");
        
        ProjectController projectController = new ProjectController();
        DepartmentController departmentController = new DepartmentController();
        ClientController clientController = new ClientController();
        EmployeeController employeeController = new EmployeeController();

        // Task 1: Calculate Project HR Cost
        System.out.println("\nTask 1: Calculate Project HR Cost");
        List<Project> projects = projectController.getAllProjects();
        if (!projects.isEmpty()) {
            int projectId = projects.get(0).getProjectId();
            BigDecimal hrCost = projectController.calculateProjectHRCost(projectId);
            System.out.println("HR Cost for Project " + projectId + ": $" + hrCost);
        }

        // Task 2: Get Projects by Department (sorted by budget)
        System.out.println("\nTask 2: Get Projects by Department");
        List<Department> departments = departmentController.getAllDepartments();
        if (!departments.isEmpty()) {
            int deptId = departments.get(0).getDepartmentId();
            List<Project> deptProjects = departmentController.getProjectsByDepartment(deptId, "budget");
            System.out.println("Active projects for Department " + deptId + ": " + deptProjects.size() + " projects");
        }

        // Task 3: Find Clients by Upcoming Project Deadline
        System.out.println("\nTask 3: Find Clients by Upcoming Project Deadline");
        List<Client> clientsWithUpcomingDeadlines = clientController.findClientsByUpcomingProjectDeadline(365);
        System.out.println("Clients with projects ending within 365 days: " + clientsWithUpcomingDeadlines.size() + " clients");

        // Task 4: Transfer Employee to Different Department
        System.out.println("\nTask 4: Transfer Employee to Different Department");
        List<Employee> employees = employeeController.getAllEmployees();
        List<Department> allDepartments = departmentController.getAllDepartments();
        
        if (employees.size() >= 1 && allDepartments.size() >= 2) {
            Employee employee = employees.get(0);
            Department targetDept = allDepartments.stream()
                .filter(d -> d.getDepartmentId() != employee.getDepartmentId())
                .findFirst()
                .orElse(null);
                
            if (targetDept != null) {
                System.out.println("Transferring " + employee.getFullName() + " to " + targetDept.getName());
                boolean transferred = employeeController.transferEmployeeToDepartment(
                    employee.getEmployeeId(), targetDept.getDepartmentId());
                System.out.println("Transfer successful: " + transferred);
            }
        }

        System.out.println("\n=== All Required Tests Completed Successfully ===");
    }
}