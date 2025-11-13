package com.example.mvpapplication.repository;

import com.example.mvpapplication.model.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Long>, EmployeeRepositoryCustom {
    List<Employee> findByDepartment(String department);
    boolean existsByEmail(String email);
}
