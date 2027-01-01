
package com.src.code.controller;

import com.src.code.dto.UserFilterRequest;
import com.src.code.dto.UserUpdateRequest;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;

import org.springframework.web.bind.annotation.*;

import org.springframework.web.multipart.MultipartFile;

import jakarta.validation.Valid;

import com.src.code.dto.UserRequest;
import com.src.code.dto.UserResponse;

import com.src.code.service.UserService;

import lombok.RequiredArgsConstructor;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
@Validated
public class UserController {

    private final UserService userService;

    @PostMapping(
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<UserResponse> createUser(

            @Valid
            @RequestPart("user")
            UserRequest request,

            @RequestPart(
                    value = "avatar",
                    required = false
            )
            MultipartFile avatar
    ) {

        UserResponse response = userService.createUser(
                request,
                avatar
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping("/verify-email")
    public ResponseEntity<Map<String, String>> verifyEmail(
            @RequestParam("token") String token) {

        userService.verifyEmail(token);

        Map<String, String> response = Map.of(
                "status", "success",
                "message", "Email verified successfully. Your account is now active."
        );

        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<Page<UserResponse>> getUsers(
            @ModelAttribute UserFilterRequest filter) {
        System.out.println("Filter: " + filter);
        Page<UserResponse> response = userService.getUsers(filter);

        return ResponseEntity.ok(response);
    }


    @PreAuthorize("hasRole('ADMIN') or #id == authentication.principal.id")
    @GetMapping("/{id}")
    public ResponseEntity<UserResponse> getUserById(
            @PathVariable Long id) {

        UserResponse response = userService.getUserById(id);

        return ResponseEntity.ok(response);
    }

    @PutMapping(
            value = "/{id}",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<UserResponse> updateUser(
            @PathVariable Long id,

            @Valid
            @RequestPart("user")
            UserUpdateRequest request,

            @RequestPart(value = "avatar", required = false)
            MultipartFile avatar) {

        UserResponse response = userService.updateUser(
                id,
                request,
                avatar
        );

        return ResponseEntity.ok(response);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/export/excel")
    public ResponseEntity<byte[]> exportUsersToExcel(
            @ModelAttribute UserFilterRequest filter) {

        byte[] excelFile = userService.exportUsersToExcel(filter);

        return ResponseEntity.ok()
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=users.xlsx"
                )
                .contentType(MediaType.parseMediaType(
                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
                ))
                .body(excelFile);
    }

}
