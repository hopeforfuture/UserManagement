package com.src.locationservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@AllArgsConstructor
public class StateResponse {

    private Integer id;
    private String name;
    private Boolean isActive;
}