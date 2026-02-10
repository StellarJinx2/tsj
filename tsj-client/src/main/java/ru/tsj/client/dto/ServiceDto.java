package ru.tsj.client.dto;

import java.math.BigDecimal;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ServiceDto {
    public Long id;
    public String name;
    public String unit;
    public BigDecimal tariffRate;
    public boolean mandatory;
    public String description;

    @Override
    public String toString() {
        return name;
    }
}
