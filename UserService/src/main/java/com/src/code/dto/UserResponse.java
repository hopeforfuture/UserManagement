
package com.src.code.dto;

import java.time.LocalDate;

import com.src.code.model.Gender;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Getter
@Setter
@NoArgsConstructor
public class UserResponse {

    private Long id;

    private String name;

    private String email;

    private Gender gender;

    private String avatarName;

    private String avatarType;

    private Integer cityId;

    private Integer stateId;

    private String address;

    private Integer occupationId;

    private LocalDate dob;

    private Integer role;

    private Integer isActive;

    private boolean emailVerificationPending;
}
