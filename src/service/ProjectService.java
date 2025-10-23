package service;

import model.Project;
import repository.ProjectRepository;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class ProjectService {
    
    private final ProjectRepository projectRepository;

    public ProjectService() {
        this.projectRepository = new ProjectRepository();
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

    public Project getProjectById(int projectId) throws SQLException {
        Optional<Project> projectOpt = projectRepository.findById(projectId);
        if (!projectOpt.isPresent()) {
            throw new IllegalArgumentException("Project not found with ID: " + projectId);
        }
        return projectOpt.get();
    }

    public List<Project> getAllProjects() throws SQLException {
        return projectRepository.findAll();
    }

    public List<Project> getProjectsByDepartment(int departmentId) throws SQLException {
        return projectRepository.findByDepartmentId(departmentId);
    }

    public boolean updateProject(Project project) throws SQLException {
        if (project.getProjectId() <= 0) {
            throw new IllegalArgumentException("Invalid project ID");
        }
        
        Optional<Project> existingProjectOpt = projectRepository.findById(project.getProjectId());
        if (!existingProjectOpt.isPresent()) {
            throw new IllegalArgumentException("Project not found with ID: " + project.getProjectId());
        }
        
        return projectRepository.update(project);
    }

    public boolean deleteProject(int projectId) throws SQLException {
        Optional<Project> projectOpt = projectRepository.findById(projectId);
        if (!projectOpt.isPresent()) {
            throw new IllegalArgumentException("Project not found with ID: " + projectId);
        }
        
        return projectRepository.delete(projectId);
    }

}