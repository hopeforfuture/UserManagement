package com.src.locationservice.dao;

import com.src.locationservice.model.City;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CityRepository extends JpaRepository<City, Integer> {

    List<City> findByState_IdOrderByNameAsc(Integer stateId);

    boolean existsByNameIgnoreCaseAndState_Id(
            String name,
            Integer stateId
    );

    boolean existsByNameIgnoreCaseAndState_IdAndIdNot(
            String name,
            Integer stateId,
            Integer id
    );

    boolean existsByIdAndState_IdAndIsActiveTrue(
            Integer cityId,
            Integer stateId
    );
}