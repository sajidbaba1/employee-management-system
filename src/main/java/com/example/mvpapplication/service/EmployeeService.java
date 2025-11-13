package com.example.mvpapplication.service;

import com.example.mvpapplication.model.Employee;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface EmployeeService {
    List<Employee> getAllEmployees();
    Employee getEmployeeById(Long id);
    Employee createEmployee(Employee employee);
    Employee updateEmployee(Long id, Employee employeeDetails);
    void deleteEmployee(Long id);
    List<Employee> getEmployeesByDepartment(String department);
    Page<Employee> searchEmployees(String search, String department, Pageable pageable);
}
