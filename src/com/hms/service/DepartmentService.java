package com.hms.service;

import java.util.List;
import com.hms.dao.DepartmentDAO;
import com.hms.model.Department;
import com.hms.util.InputValidator;
import com.hms.util.CustomExceptions.ValidationException;

public class DepartmentService {
    private final DepartmentDAO departmentDAO = new DepartmentDAO();

    public List<Department> getAllDepartments() {
        return departmentDAO.getAll();
    }

    public int createDepartment(String name, String description) {
        if (!InputValidator.isNonEmpty(name)) {
            throw new ValidationException("Department name cannot be empty.");
        }
        Department dept = new Department();
        dept.setName(name);
        dept.setDescription(description);
        return departmentDAO.create(dept);
    }

    public boolean updateDepartment(int id, String name, String description) {
        if (!InputValidator.isNonEmpty(name)) {
            throw new ValidationException("Department name cannot be empty.");
        }
        Department dept = new Department(id, name, description);
        return departmentDAO.update(dept);
    }

    public boolean deleteDepartment(int id) {
        return departmentDAO.delete(id);
    }
}
