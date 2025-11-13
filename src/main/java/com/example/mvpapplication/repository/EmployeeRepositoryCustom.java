package com.example.mvpapplication.repository;

import com.example.mvpapplication.model.Employee;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface EmployeeRepositoryCustom {
    Page<Employee> search(String search, String department, Pageable pageable);
}
