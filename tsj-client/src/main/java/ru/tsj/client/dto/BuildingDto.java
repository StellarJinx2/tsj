package ru.tsj.client.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class BuildingDto {
    public Long id;
    public String address;
    public Integer totalFloors;
    public Integer totalApartments;
    public Integer yearBuilt;
    public String managementStartDate;
    public String description;

    @Override
    public String toString() {
        return address;
    }
}
