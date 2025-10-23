package service;

import model.Department;
import model.Project;
import repository.DepartmentRepository;
import repository.ProjectRepository;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class DepartmentService {
    
    private final DepartmentRepository departmentRepository;
    private final ProjectRepository projectRepository;

    public DepartmentService() {
        this.departmentRepository = new DepartmentRepository();
        this.projectRepository = new ProjectRepository();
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

    public Department getDepartmentById(int departmentId) throws SQLException {
        Optional<Department> departmentOpt = departmentRepository.findById(departmentId);
        if (!departmentOpt.isPresent()) {
            throw new IllegalArgumentException("Department not found with ID: " + departmentId);
        }
        return departmentOpt.get();
    }

    public List<Department> getAllDepartments() throws SQLException {
        return departmentRepository.findAll();
    }

    public boolean updateDepartment(Department department) throws SQLException {
        if (department.getDepartmentId() <= 0) {
            throw new IllegalArgumentException("Invalid department ID");
        }
        
        Optional<Department> existingDepartmentOpt = departmentRepository.findById(department.getDepartmentId());
        if (!existingDepartmentOpt.isPresent()) {
            throw new IllegalArgumentException("Department not found with ID: " + department.getDepartmentId());
        }
        
        return departmentRepository.update(department);
    }

    public boolean deleteDepartment(int departmentId) throws SQLException {
        Optional<Department> departmentOpt = departmentRepository.findById(departmentId);
        if (!departmentOpt.isPresent()) {
            throw new IllegalArgumentException("Department not found with ID: " + departmentId);
        }
        
        return departmentRepository.delete(departmentId);
    }

    public List<Project> getProjectsByDepartment(int departmentId, String sortBy) throws SQLException {
        Optional<Department> departmentOpt = departmentRepository.findById(departmentId);
        if (!departmentOpt.isPresent()) {
            throw new IllegalArgumentException("Department not found with ID: " + departmentId);
        }

        return projectRepository.findActiveByDepartmentId(departmentId, sortBy);
    }

}