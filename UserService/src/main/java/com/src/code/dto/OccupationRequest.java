package com.src.code.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Getter
@Setter
@NoArgsConstructor
public class OccupationRequest {

    @NotBlank(message = "Occupation name is required")
    @Size(min = 2, max = 100, message = "Occupation name must be between 2 and 100 characters")
    private String name;
}