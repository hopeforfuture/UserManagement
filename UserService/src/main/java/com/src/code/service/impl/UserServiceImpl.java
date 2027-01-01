
package com.src.code.service.impl;

import java.io.IOException;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.HexFormat;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

import com.src.code.dto.*;
import com.src.code.exception.user.*;
import com.src.code.util.UserExcelExporter;
import org.springframework.beans.factory.annotation.Value;
import feign.FeignException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.util.UriComponentsBuilder;

import com.src.code.client.CityClient;
import com.src.code.client.StateClient;

import com.src.code.dao.UserRepository;
import com.src.code.dao.OccupationRepository;
import com.src.code.dao.EmailVerificationTokenRepository;

import com.src.code.exception.occupation.OccupationNotFoundException;

import com.src.code.model.User;
import com.src.code.model.Occupation;
import com.src.code.model.EmailVerificationToken;
import com.src.code.specification.UserSpecification;

import com.src.code.service.UserService;
import com.src.code.service.email.EmailService;
import com.src.code.util.ImageValidator;

import lombok.RequiredArgsConstructor;

import org.springframework.security.crypto.password.PasswordEncoder;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import feign.RetryableException;
import org.springframework.transaction.annotation.Transactional;

import com.src.code.mapper.UserMapper;
import com.src.code.exception.user.UserNotFoundException;
import com.src.code.model.User;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    private final OccupationRepository occupationRepository;

    private final EmailVerificationTokenRepository tokenRepository;

    private final StateClient stateClient;

    private final CityClient cityClient;

    private final PasswordEncoder passwordEncoder;

    private final ImageValidator imageValidator;

    private final EmailService emailService;

    private final UserMapper userMapper;

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    @Value("${app.email.verification.base-url}")
    private String verificationBaseUrl;

    @Value("${app.email.verification.expiry-minutes:30}")
    private long tokenExpiryMinutes;


    @Override
    @Transactional
    public UserResponse createUser(
            UserRequest request,
            MultipartFile avatar) {

        try {

            // 1. Normalize email
            String email = request.getEmail()
                    .trim()
                    .toLowerCase(Locale.ROOT);

            // 2. Check duplicate email
            if (userRepository.existsByEmail(email)) {

                throw new UserAlreadyExistsException(
                        "Email is already registered: " + email
                );
            }

            // 3. Validate state
            validateState(request.getStateId());

            // 4. Validate city
            validateCity(request.getCityId());

            // 5. Validate city-state relationship
            validateCityState(
                    request.getCityId(),
                    request.getStateId()
            );

            // 6. Validate occupation
            validateOccupation(request.getOccupationId());

            // 7. Validate optional image
            imageValidator.validate(avatar);

            // 8. Create User entity
            User user = new User();

            user.setName(request.getName().trim());

            user.setEmail(email);

            user.setPassword(
                    passwordEncoder.encode(request.getPassword())
            );

            user.setGender(request.getGender());

            user.setCityId(request.getCityId());

            user.setStateId(request.getStateId());

            user.setAddress(request.getAddress().trim());

            user.setOccupationId(request.getOccupationId());

            user.setDob(request.getDob());

            // Default role and inactive status
            user.setRole(2);

            user.setIsActive(0);

            // 9. Store optional avatar
            if (avatar != null && !avatar.isEmpty()) {

                user.setAvatarName(avatar.getOriginalFilename());

                user.setAvatarType(avatar.getContentType());

                user.setAvatarData(avatar.getBytes());
            }

            // 10. Save user
            User savedUser = userRepository.save(user);

            // 11. Generate verification token
            String token = generateVerificationToken();

            EmailVerificationToken verificationToken =
                    new EmailVerificationToken();

            verificationToken.setUserId(savedUser.getId());

            verificationToken.setToken(token);

            verificationToken.setExpiryDate(
                    LocalDateTime.now().plusMinutes(tokenExpiryMinutes)
            );

            verificationToken.setIsUsed(false);

            tokenRepository.save(verificationToken);

            // 12. Generate verification URL
            String verificationUrl = UriComponentsBuilder
                    .fromUriString(verificationBaseUrl)
                    .queryParam("token", token)
                    .build()
                    .encode()
                    .toUriString();

            // 13. Send verification email
            emailService.sendVerificationEmail(
                    savedUser.getEmail(),
                    savedUser.getName(),
                    verificationUrl
            );

            // 14. Prepare response
            return userMapper.toResponse(savedUser);

        } catch (UserAlreadyExistsException |
                 InvalidCityException |
                 InvalidStateException |
                 OccupationNotFoundException |
                 LocationServiceUnavailableException |
                 LocationServiceIntegrationException ex) {

            throw ex;

        } catch (RetryableException ex) {

            throw new LocationServiceUnavailableException(
                    "Location Service is currently unavailable"
            );

        } catch (FeignException ex) {

            throw new LocationServiceIntegrationException(
                    "Unexpected response from Location Service"
            );

        } catch (IOException ex) {

            throw new UserOperationException(
                    "Unable to process uploaded image",
                    ex
            );

        } catch (UserOperationException ex) {

            throw ex;

        } catch (Exception ex) {

            throw new UserOperationException(
                    "Unable to create user",
                    ex
            );
        }
    }


    // Validate state through Location Service
    private void validateState(Integer stateId) {

        Boolean active = stateClient.isActiveState(stateId);

        if (!Boolean.TRUE.equals(active)) {

            throw new InvalidStateException(
                    "State does not exist or is inactive: " + stateId
            );
        }
    }


    // Validate city through Location Service
    private void validateCity(Integer cityId) {

        Boolean active = cityClient.isActiveCity(cityId);

        if (!Boolean.TRUE.equals(active)) {

            throw new InvalidCityException(
                    "City does not exist or is inactive: " + cityId
            );
        }
    }


    // Validate city belongs to the supplied state
    private void validateCityState(
            Integer cityId,
            Integer stateId) {

        Boolean valid = cityClient.isValidCityForState(
                cityId,
                stateId
        );

        if (!Boolean.TRUE.equals(valid)) {

            throw new InvalidCityException(
                    "City ID " + cityId +
                            " does not belong to State ID " + stateId
            );
        }
    }


    // Validate occupation
    private void validateOccupation(Integer occupationId) {

        Occupation occupation = occupationRepository
                .findById(occupationId.longValue())
                .orElseThrow(() ->
                        new OccupationNotFoundException(
                                "Occupation not found: " + occupationId
                        )
                );

        if (!Integer.valueOf(1).equals(occupation.getIsActive())) {

            throw new OccupationNotFoundException(
                    "Occupation is inactive: " + occupationId
            );
        }
    }


    // Generate cryptographically random token
    private String generateVerificationToken() {

        byte[] bytes = new byte[32];

        SECURE_RANDOM.nextBytes(bytes);

        return HexFormat.of().formatHex(bytes);
    }

    @Override
    @Transactional
    public void verifyEmail(String token) {

        // 1. Validate token input
        if (token == null || token.isBlank()) {
            throw new InvalidVerificationTokenException(
                    "Verification token is required"
            );
        }

        // 2. Find verification token
        EmailVerificationToken verificationToken =
                tokenRepository.findByToken(token)
                        .orElseThrow(() ->
                                new InvalidVerificationTokenException(
                                        "Invalid verification link"
                                )
                        );

        // 3. Check whether token has already been used
        if (Boolean.TRUE.equals(verificationToken.getIsUsed())) {
            throw new EmailAlreadyVerifiedException(
                    "This verification link has already been used"
            );
        }

        // 4. Check token expiry
        if (verificationToken.getExpiryDate() == null ||
                !verificationToken.getExpiryDate().isAfter(LocalDateTime.now())) {

            throw new VerificationTokenExpiredException(
                    "Verification link has expired. Please request a new link."
            );
        }

        // 5. Find associated user
        User user = userRepository.findById(verificationToken.getUserId())
                .orElseThrow(() ->
                        new UserNotFoundException(
                                "User associated with this token was not found"
                        )
                );

        // 6. Check whether user is already active
        if (Integer.valueOf(1).equals(user.getIsActive())) {
            throw new EmailAlreadyVerifiedException(
                    "Your email address has already been verified"
            );
        }

        // 7. Activate user account
        user.setIsActive(1);

        userRepository.save(user);

        // 8. Mark verification token as used
        verificationToken.setIsUsed(true);

        tokenRepository.save(verificationToken);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<UserResponse> getUsers(UserFilterRequest filter) {

        // Validate pagination
        int page = filter.getPage() == null ? 0 : filter.getPage();

        int size = filter.getSize() == null ? 10 : filter.getSize();

        if (page < 0) {
            throw new IllegalArgumentException(
                    "Page number cannot be negative"
            );
        }

        if (size < 1 || size > 100) {
            throw new IllegalArgumentException(
                    "Page size must be between 1 and 100"
            );
        }

        // Allow only approved sorting fields
        List<String> allowedSortFields = List.of(
                "id",
                "name",
                "email",
                "gender",
                "dob",
                "createdAt",
                "updatedAt"
        );

        String sortBy = filter.getSortBy();

        if (sortBy == null || sortBy.isBlank()) {
            sortBy = "createdAt";
        }

        if (!allowedSortFields.contains(sortBy)) {
            throw new IllegalArgumentException(
                    "Invalid sorting field: " + sortBy
            );
        }

        // Validate sorting direction
        Sort.Direction direction;

        try {
            direction = Sort.Direction.fromString(
                    filter.getDirection() == null
                            ? "desc"
                            : filter.getDirection()
            );
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException(
                    "Sorting direction must be either ASC or DESC"
            );
        }

        // Create Pageable object
        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(direction, sortBy)
        );

        // Create dynamic specification
        Specification<User> specification =
                UserSpecification.filterUsers(filter);

        // Execute query
        Page<User> users = userRepository.findAll(
                specification,
                pageable
        );

        // Convert User model to UserResponse
        return users.map(userMapper::toResponse);
    }


    @Override
    @Transactional(readOnly = true)
    public UserResponse getUserById(Long id) {

        if (id == null || id <= 0) {
            throw new IllegalArgumentException("Invalid user ID");
        }

        User user = userRepository.findById(id)
                .orElseThrow(() ->
                        new UserNotFoundException(
                                "User not found with id: " + id
                        )
                );

        return userMapper.toResponse(user);
    }


    @Override
    @Transactional
    public UserResponse updateUser(
            Long id,
            UserUpdateRequest request,
            MultipartFile avatar) {

        // 1. Validate user ID
        if (id == null || id <= 0) {
            throw new InvalidUserDataException("Invalid user ID");
        }

        // 2. Find existing user
        User user = userRepository.findById(id)
                .orElseThrow(() ->
                        new UserNotFoundException(
                                "User not found with id: " + id
                        )
                );

        // 3. Validate state
        Boolean activeState = stateClient.isActiveState(
                request.getStateId()
        );

        if (!Boolean.TRUE.equals(activeState)) {
            throw new InvalidUserDataException(
                    "Selected state does not exist or is inactive"
            );
        }

        // 4. Validate city
        Boolean activeCity = cityClient.isActiveCity(
                request.getCityId()
        );

        if (!Boolean.TRUE.equals(activeCity)) {
            throw new InvalidUserDataException(
                    "Selected city does not exist or is inactive"
            );
        }

        // 5. Verify city belongs to selected state
        Boolean validCity = cityClient.isValidCityForState(
                request.getCityId(),
                request.getStateId()
        );

        if (!Boolean.TRUE.equals(validCity)) {
            throw new InvalidUserDataException(
                    "Selected city does not belong to the selected state"
            );
        }

        // 6. Validate occupation
        Occupation occupation = occupationRepository
                .findById(request.getOccupationId().longValue())
                .orElseThrow(() ->
                        new InvalidUserDataException(
                                "Selected occupation does not exist"
                        )
                );

        if (!Integer.valueOf(1).equals(occupation.getIsActive())) {
            throw new InvalidUserDataException(
                    "Selected occupation is inactive"
            );
        }

        // 7. Update profile fields
        user.setName(request.getName().trim());
        user.setGender(request.getGender());
        user.setCityId(request.getCityId());
        user.setStateId(request.getStateId());
        user.setAddress(request.getAddress().trim());
        user.setOccupationId(request.getOccupationId());
        user.setDob(request.getDob());

        // 8. Update avatar only when a new file is provided
        if (avatar != null && !avatar.isEmpty()) {
            updateAvatar(user, avatar);
        }

        // 9. Save updated user
        User updatedUser = userRepository.save(user);

        // 10. Return response DTO
        return userMapper.toResponse(updatedUser);
    }

    private void updateAvatar(User user, MultipartFile avatar) {

        imageValidator.validate(avatar);

        try {
            user.setAvatarName(avatar.getOriginalFilename());
            user.setAvatarType(avatar.getContentType());
            user.setAvatarData(avatar.getBytes());

        } catch (IOException ex) {
            throw new InvalidUserDataException(
                    "Unable to process uploaded avatar"
            );
        }
    }

    @Override
    public byte[] exportUsersToExcel(UserFilterRequest filter) {

        // Step 1: Fetch filtered users
        Specification<User> specification =
                UserSpecification.filterUsers(filter);

        List<User> users = userRepository.findAll(specification);

        // Step 2: Collect unique IDs
        List<Integer> stateIds = users.stream()
                .map(User::getStateId)
                .filter(Objects::nonNull)
                .distinct()
                .toList();

        List<Integer> cityIds = users.stream()
                .map(User::getCityId)
                .filter(Objects::nonNull)
                .distinct()
                .toList();

        List<Integer> occupationIds = users.stream()
                .map(User::getOccupationId)
                .filter(Objects::nonNull)
                .distinct()
                .toList();

        // Step 3: Fetch State details
        Map<Integer, String> stateMap = stateIds.isEmpty()
                ? Map.of()
                : stateClient.getStatesByIds(stateIds)
                .stream()
                .collect(Collectors.toMap(
                        StateResponse::getId,
                        StateResponse::getName
                ));

        // Step 4: Fetch City details
        Map<Integer, String> cityMap = cityIds.isEmpty()
                ? Map.of()
                : cityClient.getCitiesByIds(cityIds)
                .stream()
                .collect(Collectors.toMap(
                        CityResponse::getId,
                        CityResponse::getName
                ));

        // Step 5: Fetch Occupation details
        // Step 5: Fetch Occupation details
        Map<Integer, String> occupationMap = occupationIds.isEmpty()
                ? Map.of()
                : occupationRepository.findAllByIdIn(occupationIds)
                .stream()
                .collect(Collectors.toMap(
                        Occupation::getId,
                        Occupation::getName
                ));

        // Step 6: Generate Excel
        return UserExcelExporter.export(
                users,
                stateMap,
                cityMap,
                occupationMap
        );
    }
}
