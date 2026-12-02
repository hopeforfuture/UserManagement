
package com.src.code.model;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(
        name = "users",
        indexes = {
                // Search users by name
                @Index(name = "idx_users_name", columnList = "name"),

                // Filter users by gender
                @Index(name = "idx_users_gender", columnList = "gender"),

                // Filter users by city
                @Index(name = "idx_users_city_id", columnList = "city_id"),

                // Filter users by state
                @Index(name = "idx_users_state_id", columnList = "state_id"),

                // Filter users by occupation
                @Index(name = "idx_users_occupation_id", columnList = "occupation_id"),

                // Filter active/inactive users
                @Index(name = "idx_users_is_active", columnList = "is_active"),

                // Filter users by date of birth
                @Index(name = "idx_users_dob", columnList = "dob"),

                // Frequently used combined filters
                @Index(
                        name = "idx_users_state_city",
                        columnList = "state_id, city_id"
                ),

                @Index(
                        name = "idx_users_active_created",
                        columnList = "is_active, created_at"
                )
        }
)
public class User extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "email", nullable = false, unique = true, length = 150)
    private String email;

    @Column(name = "password", nullable = false, length = 255)
    private String password;

    @Enumerated(EnumType.STRING)
    @Column(name = "gender", nullable = false, length = 1)
    private Gender gender;

    @Column(name = "avatar_name")
    private String avatarName;

    @Column(name = "avatar_type")
    private String avatarType;

    @Lob
    @Column(name = "avatar_data", columnDefinition = "MEDIUMBLOB")
    private byte[] avatarData;

    @Column(name = "city_id", nullable = false)
    private Integer cityId;

    @Column(name = "state_id", nullable = false)
    private Integer stateId;

    @Column(name = "address", nullable = false, length = 500)
    private String address;

    @Column(name = "occupation_id", nullable = false)
    private Integer occupationId;

    @Column(name = "dob", nullable = false)
    private LocalDate dob;

    /**
     * 1 = Admin
     * 2 = User
     */
    @Column(name = "role", nullable = false)
    private Integer role = 2;

    /**
     * 1 = Active
     * 0 = Inactive
     */
    @Column(name = "is_active", nullable = false)
    private Integer isActive = 0;

}
