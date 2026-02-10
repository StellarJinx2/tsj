package ru.tsj.client.dto;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ApartmentDto {
    public Long id;

    public BuildingRef building;
    public String apartmentNumber;
    public BigDecimal totalArea;
    public BigDecimal livingArea;
    public Integer roomsCount;
    public ApartmentStatus status;
    public boolean active = true;

    public List<OwnerDto> owners = new ArrayList<>();

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class BuildingRef {
        public Long id;
        public BuildingRef() {}
        public BuildingRef(Long id) { this.id = id; }
    }
}
