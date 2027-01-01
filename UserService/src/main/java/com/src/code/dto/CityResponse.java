package com.src.code.dto;

import lombok.Data;

@Data
public class CityResponse {

    private Integer id;

    private String name;

    private Integer stateId;

    private Boolean isActive;
}