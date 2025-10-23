package controller;

import model.Project;
import service.ProjectService;
import service.EmployeeManagementService;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

public class ProjectController {
    
    private final ProjectService projectService;
    private final EmployeeManagementService employeeService;

    public ProjectController() {
        this.projectService = new ProjectService();
        this.employeeService = new EmployeeManagementService();
    }

    public Project createProject(Project project) throws SQLException {
        return projectService.createProject(project);
    }

    public Project getProjectById(int projectId) throws SQLException {
        return projectService.getProjectById(projectId);
    }

    public List<Project> getAllProjects() throws SQLException {
        return projectService.getAllProjects();
    }

    public List<Project> getProjectsByDepartment(int departmentId) throws SQLException {
        return projectService.getProjectsByDepartment(departmentId);
    }

    public boolean updateProject(Project project) throws SQLException {
        return projectService.updateProject(project);
    }

    public boolean deleteProject(int projectId) throws SQLException {
        return projectService.deleteProject(projectId);
    }

    public BigDecimal calculateProjectHRCost(int projectId) throws SQLException {
        return employeeService.calculateProjectHRCost(projectId);
    }
}