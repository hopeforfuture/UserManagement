package com.src.code.dao;

import org.springframework.data.jpa.repository.JpaRepository;

import com.src.code.model.RevokedToken;

public interface RevokedTokenRepository
        extends JpaRepository<RevokedToken, String> {

}
