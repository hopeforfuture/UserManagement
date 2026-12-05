
package com.src.code.mapper;

import org.springframework.stereotype.Component;

import com.src.code.dto.UserResponse;
import com.src.code.model.User;

@Component
public class UserMapper {

    public UserResponse toResponse(User user) {

        UserResponse response = new UserResponse();

        response.setId(user.getId());
        response.setName(user.getName());
        response.setEmail(user.getEmail());
        response.setGender(user.getGender());
        response.setAvatarName(user.getAvatarName());
        response.setAvatarType(user.getAvatarType());
        response.setCityId(user.getCityId());
        response.setStateId(user.getStateId());
        response.setAddress(user.getAddress());
        response.setOccupationId(user.getOccupationId());
        response.setDob(user.getDob());
        response.setRole(user.getRole());
        response.setIsActive(user.getIsActive());

        return response;
    }
}
