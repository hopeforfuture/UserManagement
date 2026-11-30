package com.src.locationservice.dto;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class CityResponse {

    private Integer id;
    private String name;
    private Boolean isActive;
    private Integer stateId;
    private String stateName;
}