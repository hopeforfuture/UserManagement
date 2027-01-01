package com.src.code.dao;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.src.code.model.Occupation;

import java.util.List;
import java.util.Optional;

@Repository
public interface OccupationRepository extends JpaRepository<Occupation, Long> {

    Optional<Occupation> findByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCase(String name);

    List<Occupation> findByIsActive(Integer isActive);

    boolean existsByIdAndIsActive(Long id, Integer isActive);

    List<Occupation> findAllByIdIn(List<Integer> ids);
}