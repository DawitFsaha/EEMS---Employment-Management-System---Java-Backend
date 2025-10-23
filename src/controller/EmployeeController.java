package controller;

import model.Employee;
import service.EmployeeService;

import java.sql.SQLException;
import java.util.List;

public class EmployeeController {
    
    private final EmployeeService employeeService;

    public EmployeeController() {
        this.employeeService = new EmployeeService();
    }

    public Employee createEmployee(Employee employee) throws SQLException {
        return employeeService.createEmployee(employee);
    }

    public Employee getEmployeeById(int employeeId) throws SQLException {
        return employeeService.getEmployeeById(employeeId);
    }

    public List<Employee> getAllEmployees() throws SQLException {
        return employeeService.getAllEmployees();
    }

    public List<Employee> getEmployeesByDepartment(int departmentId) throws SQLException {
        return employeeService.getEmployeesByDepartment(departmentId);
    }

    public List<Employee> getEmployeesByProject(int projectId) throws SQLException {
        return employeeService.getEmployeesByProject(projectId);
    }

    public boolean updateEmployee(Employee employee) throws SQLException {
        return employeeService.updateEmployee(employee);
    }

    public boolean deleteEmployee(int employeeId) throws SQLException {
        return employeeService.deleteEmployee(employeeId);
    }

    public boolean transferEmployeeToDepartment(int employeeId, int newDepartmentId) throws SQLException {
        return employeeService.transferEmployeeToDepartment(employeeId, newDepartmentId);
    }

    public boolean performEmployeeTransferDemo() throws SQLException {
        return employeeService.performEmployeeTransferDemo();
    }
}