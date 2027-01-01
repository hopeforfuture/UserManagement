package com.src.code.dto;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Getter
@Setter
@NoArgsConstructor
public class OccupationResponse {

    private Long id;

    private String name;

    private Integer isActive;
}