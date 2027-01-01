package com.src.code.client;

import com.src.code.dto.CityResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@FeignClient(
        name = "location-service",
        contextId = "cityClient",
        url = "${services.location-service.url}"
)
public interface CityClient {

    @GetMapping("/api/v1/cities/{id}/active")
    Boolean isActiveCity(@PathVariable("id") Integer id);

    @GetMapping(
            "/api/v1/cities/{cityId}/valid-for-state/{stateId}"
    )
    Boolean isValidCityForState(
            @PathVariable("cityId") Integer cityId,
            @PathVariable("stateId") Integer stateId
    );

    @GetMapping("/api/v1/cities/by-ids")
    List<CityResponse> getCitiesByIds(
            @RequestParam("ids") List<Integer> ids
    );
}