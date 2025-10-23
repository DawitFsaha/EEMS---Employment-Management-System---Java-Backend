package controller;

import model.Department;
import model.Project;
import service.DepartmentService;

import java.sql.SQLException;
import java.util.List;

public class DepartmentController {
    
    private final DepartmentService departmentService;

    public DepartmentController() {
        this.departmentService = new DepartmentService();
    }

    public Department createDepartment(Department department) throws SQLException {
        return departmentService.createDepartment(department);
    }

    public Department getDepartmentById(int departmentId) throws SQLException {
        return departmentService.getDepartmentById(departmentId);
    }

    public List<Department> getAllDepartments() throws SQLException {
        return departmentService.getAllDepartments();
    }

    public boolean updateDepartment(Department department) throws SQLException {
        return departmentService.updateDepartment(department);
    }

    public boolean deleteDepartment(int departmentId) throws SQLException {
        return departmentService.deleteDepartment(departmentId);
    }

    public List<Project> getProjectsByDepartment(int departmentId, String sortBy) throws SQLException {
        return departmentService.getProjectsByDepartment(departmentId, sortBy);
    }
}