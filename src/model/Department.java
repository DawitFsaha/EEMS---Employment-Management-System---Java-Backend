package model;

import java.math.BigDecimal;

public class Department {
    private int departmentId;
    private String name;
    private String location;
    private BigDecimal annualBudget;

    public Department(int departmentId, String name, String location, BigDecimal annualBudget) {
        this.departmentId = departmentId;
        this.name = name;
        this.location = location;
        this.annualBudget = annualBudget;
    }

    public Department(String name, String location, BigDecimal annualBudget) {
        this.name = name;
        this.location = location;
        this.annualBudget = annualBudget;
    }

    public int getDepartmentId() {
        return departmentId;
    }

    public void setDepartmentId(int departmentId) {
        this.departmentId = departmentId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public BigDecimal getAnnualBudget() {
        return annualBudget;
    }

    public void setAnnualBudget(BigDecimal annualBudget) {
        this.annualBudget = annualBudget;
    }

    @Override
    public String toString() {
        return "Department{" +
                "departmentId=" + departmentId +
                ", name='" + name + '\'' +
                ", location='" + location + '\'' +
                ", annualBudget=" + annualBudget +
                '}';
    }
}