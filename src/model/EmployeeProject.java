package model;

import java.math.BigDecimal;

public class EmployeeProject {
    private int employeeId;
    private int projectId;
    private BigDecimal allocationPercentage;

    public EmployeeProject() {
    }

    public EmployeeProject(int employeeId, int projectId, BigDecimal allocationPercentage) {
        this.employeeId = employeeId;
        this.projectId = projectId;
        this.allocationPercentage = allocationPercentage;
    }

    public int getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(int employeeId) {
        this.employeeId = employeeId;
    }

    public int getProjectId() {
        return projectId;
    }

    public void setProjectId(int projectId) {
        this.projectId = projectId;
    }

    public BigDecimal getAllocationPercentage() {
        return allocationPercentage;
    }

    public void setAllocationPercentage(BigDecimal allocationPercentage) {
        this.allocationPercentage = allocationPercentage;
    }

    @Override
    public String toString() {
        return "EmployeeProject{" +
                "employeeId=" + employeeId +
                ", projectId=" + projectId +
                ", allocationPercentage=" + allocationPercentage +
                '}';
    }
}