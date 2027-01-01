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