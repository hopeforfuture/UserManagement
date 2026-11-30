package com.src.code.model;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "users")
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