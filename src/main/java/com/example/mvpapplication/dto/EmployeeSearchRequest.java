package com.example.mvpapplication.dto;

import lombok.Data;

@Data
public class EmployeeSearchRequest {
    private String searchTerm;
    private String department;
    private String sortBy = "firstName";
    private String sortDirection = "asc";
    private Integer page = 0;
    private Integer size = 10;
}
