
package com.src.code.service;

import com.src.code.dto.UserFilterRequest;
import org.springframework.data.domain.Page;
import org.springframework.web.multipart.MultipartFile;
import com.src.code.dto.UserUpdateRequest;
import com.src.code.dto.UserResponse;

import com.src.code.dto.UserRequest;
import com.src.code.dto.UserResponse;

public interface UserService {

    UserResponse createUser(
            UserRequest request,
            MultipartFile avatar
    );

    void verifyEmail(String token);

    Page<UserResponse> getUsers(UserFilterRequest filter);

    UserResponse getUserById(Long id);

    UserResponse updateUser(
            Long id,
            UserUpdateRequest request,
            MultipartFile avatar
    );

    byte[] exportUsersToExcel(UserFilterRequest filter);
}
