package com.src.locationservice.controller;

import com.src.locationservice.dto.CityRequest;
import com.src.locationservice.dto.CityResponse;
import com.src.locationservice.service.CityService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/cities")
@RequiredArgsConstructor
public class CityController {

    private final CityService cityService;

    // CREATE
    @PostMapping
    public ResponseEntity<CityResponse> createCity(
            @Valid @RequestBody CityRequest request
    ) {
        CityResponse response = cityService.createCity(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // READ ALL
    @GetMapping
    public Page<CityResponse> getAllCities(Pageable pageable) {
        return cityService.getAllCities(pageable);
    }

    // READ BY ID
    @GetMapping("/{id}")
    public ResponseEntity<CityResponse> getCityById(
            @PathVariable Integer id
    ) {
        return ResponseEntity.ok(
                cityService.getCityById(id)
        );
    }

    // UPDATE
    @PutMapping("/{id}")
    public ResponseEntity<CityResponse> updateCity(
            @PathVariable Integer id,
            @Valid @RequestBody CityRequest request
    ) {
        return ResponseEntity.ok(
                cityService.updateCity(id, request)
        );
    }

    // DELETE
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCity(
            @PathVariable Integer id
    ) {
        cityService.deleteCity(id);

        return ResponseEntity.noContent().build();
    }

    // GET CITIES BY STATE
    @GetMapping("/state/{stateId}")
    public ResponseEntity<List<CityResponse>> getCitiesByState(
            @PathVariable Integer stateId
    ) {
        return ResponseEntity.ok(
                cityService.getCitiesByState(stateId)
        );
    }

    // ACTIVATE / DEACTIVATE
    @PatchMapping("/{id}/status")
    public ResponseEntity<CityResponse> updateCityStatus(
            @PathVariable Integer id,
            @RequestParam Boolean isActive
    ) {
        return ResponseEntity.ok(
                cityService.updateCityStatus(id, isActive)
        );
    }

    @PostMapping("/bulk")
    public ResponseEntity<List<CityResponse>> createCities(
            @Valid @RequestBody List<@Valid CityRequest> requests
    ) {
        List<CityResponse> responses =
                cityService.createCities(requests);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(responses);
    }

    // CHECK WHETHER CITY IS ACTIVE
    @GetMapping("/{id}/active")
    public ResponseEntity<Boolean> isActiveCity(
            @PathVariable Integer id
    ) {
        return ResponseEntity.ok(
                cityService.isActiveCity(id)
        );
    }

    // VALIDATE CITY AGAINST STATE
    @GetMapping("/{cityId}/valid-for-state/{stateId}")
    public ResponseEntity<Boolean> isValidCityForState(
            @PathVariable Integer cityId,
            @PathVariable Integer stateId
    ) {
        return ResponseEntity.ok(
                cityService.isValidCityForState(cityId, stateId)
        );
    }

    @GetMapping("/by-ids")
    public ResponseEntity<List<CityResponse>> getCitiesByIds(
            @RequestParam List<Integer> ids) {

        return ResponseEntity.ok(
                cityService.getCitiesByIds(ids)
        );
    }
}