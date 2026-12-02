package com.src.code.dto;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;

import com.src.code.model.Gender;

import lombok.Data;

@Data
public class UserFilterRequest {

    // Search filters
    private String name;
    private String email;

    private Gender gender;

    private Integer cityId;
    private Integer stateId;
    private Integer occupationId;
    private Integer isActive;

    // Date of birth filters
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate dobFrom;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate dobTo;

    // Pagination
    private Integer page = 0;
    private Integer size = 10;

    // Sorting
    private String sortBy = "createdAt";
    private String direction = "desc";
}