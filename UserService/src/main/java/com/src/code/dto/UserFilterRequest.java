
package com.src.code.dto;

import java.time.LocalDate;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;

import com.src.code.model.Gender;

import lombok.Data;

@Data
public class UserFilterRequest {

    private String name;

    private String email;

    private Gender gender;

    private List<Integer> cityIds;

    private List<Integer> stateIds;

    private Integer occupationId;

    private Integer isActive;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate dobFrom;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate dobTo;

    private Integer page = 0;

    private Integer size = 10;

    private String sortBy = "createdAt";

    private String direction = "desc";
}
