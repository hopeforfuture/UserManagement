package com.src.code.specification;

import java.util.ArrayList;
import java.util.List;

import org.springframework.data.jpa.domain.Specification;

import jakarta.persistence.criteria.Predicate;

import com.src.code.dto.UserFilterRequest;
import com.src.code.model.User;

public class UserSpecification {

    public static Specification<User> filterUsers(
            UserFilterRequest filter) {

        return (root, query, criteriaBuilder) -> {

            List<Predicate> predicates = new ArrayList<>();

            // 1. Filter by name (partial match)
            if (filter.getName() != null &&
                    !filter.getName().isBlank()) {

                predicates.add(
                        criteriaBuilder.like(
                                criteriaBuilder.lower(root.get("name")),
                                "%" + filter.getName().trim().toLowerCase() + "%"
                        )
                );
            }

            // 2. Filter by email (partial match)
            if (filter.getEmail() != null &&
                    !filter.getEmail().isBlank()) {

                predicates.add(
                        criteriaBuilder.like(
                                criteriaBuilder.lower(root.get("email")),
                                "%" + filter.getEmail().trim().toLowerCase() + "%"
                        )
                );
            }

            // 3. Filter by gender
            if (filter.getGender() != null) {

                predicates.add(
                        criteriaBuilder.equal(
                                root.get("gender"),
                                filter.getGender()
                        )
                );
            }

            // 4. Filter by city
            if (filter.getCityId() != null) {

                predicates.add(
                        criteriaBuilder.equal(
                                root.get("cityId"),
                                filter.getCityId()
                        )
                );
            }

            // 5. Filter by state
            if (filter.getStateId() != null) {

                predicates.add(
                        criteriaBuilder.equal(
                                root.get("stateId"),
                                filter.getStateId()
                        )
                );
            }

            // 6. Filter by occupation
            if (filter.getOccupationId() != null) {

                predicates.add(
                        criteriaBuilder.equal(
                                root.get("occupationId"),
                                filter.getOccupationId()
                        )
                );
            }

            // 7. Filter by active/inactive status
            if (filter.getIsActive() != null) {

                predicates.add(
                        criteriaBuilder.equal(
                                root.get("isActive"),
                                filter.getIsActive()
                        )
                );
            }

            // 8. Filter by DOB from
            if (filter.getDobFrom() != null) {

                predicates.add(
                        criteriaBuilder.greaterThanOrEqualTo(
                                root.get("dob"),
                                filter.getDobFrom()
                        )
                );
            }

            // 9. Filter by DOB to
            if (filter.getDobTo() != null) {

                predicates.add(
                        criteriaBuilder.lessThanOrEqualTo(
                                root.get("dob"),
                                filter.getDobTo()
                        )
                );
            }

            // Combine all conditions using AND
            return criteriaBuilder.and(
                    predicates.toArray(new Predicate[0])
            );
        };
    }
}