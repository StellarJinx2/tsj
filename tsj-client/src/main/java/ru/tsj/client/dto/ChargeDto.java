package ru.tsj.client.dto;

import java.math.BigDecimal;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ChargeDto {
    public Long id;

    public ApartmentRef apartment;
    public ServiceRef service;

    public String periodMonth;
    public BigDecimal amount;
    public boolean paid;

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class ApartmentRef { public Long id; public ApartmentRef() {} public ApartmentRef(Long id){this.id=id;} }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class ServiceRef { public Long id; public ServiceRef() {} public ServiceRef(Long id){this.id=id;} }
}
