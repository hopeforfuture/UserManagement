
package com.src.code.specification;

import java.util.ArrayList;
import java.util.List;

import org.springframework.data.jpa.domain.Specification;

import com.src.code.dto.UserFilterRequest;
import com.src.code.model.User;

import jakarta.persistence.criteria.Predicate;

public class UserSpecification {

    public static Specification<User> filterUsers(UserFilterRequest filter) {

        return (root, query, criteriaBuilder) -> {

            List<Predicate> predicates = new ArrayList<>();

            if (filter.getName() != null && !filter.getName().isBlank()) {
                predicates.add(
                        criteriaBuilder.like(
                                criteriaBuilder.lower(root.get("name")),
                                "%" + filter.getName().toLowerCase() + "%"
                        )
                );
            }

            if (filter.getEmail() != null && !filter.getEmail().isBlank()) {
                predicates.add(
                        criteriaBuilder.like(
                                criteriaBuilder.lower(root.get("email")),
                                "%" + filter.getEmail().toLowerCase() + "%"
                        )
                );
            }

            if (filter.getGender() != null) {
                predicates.add(
                        criteriaBuilder.equal(
                                root.get("gender"),
                                filter.getGender()
                        )
                );
            }

            // Multiple state IDs
            if (filter.getStateIds() != null &&
                    !filter.getStateIds().isEmpty()) {

                predicates.add(
                        root.get("stateId").in(filter.getStateIds())
                );
            }

            // Multiple city IDs
            if (filter.getCityIds() != null &&
                    !filter.getCityIds().isEmpty()) {

                predicates.add(
                        root.get("cityId").in(filter.getCityIds())
                );
            }

            if (filter.getOccupationId() != null) {
                predicates.add(
                        criteriaBuilder.equal(
                                root.get("occupationId"),
                                filter.getOccupationId()
                        )
                );
            }

            if (filter.getIsActive() != null) {
                predicates.add(
                        criteriaBuilder.equal(
                                root.get("isActive"),
                                filter.getIsActive()
                        )
                );
            }

            if (filter.getDobFrom() != null) {
                predicates.add(
                        criteriaBuilder.greaterThanOrEqualTo(
                                root.get("dob"),
                                filter.getDobFrom()
                        )
                );
            }

            if (filter.getDobTo() != null) {
                predicates.add(
                        criteriaBuilder.lessThanOrEqualTo(
                                root.get("dob"),
                                filter.getDobTo()
                        )
                );
            }

            return criteriaBuilder.and(
                    predicates.toArray(new Predicate[0])
            );
        };
    }
}
