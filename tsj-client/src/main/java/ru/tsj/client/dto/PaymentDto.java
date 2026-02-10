package ru.tsj.client.dto;

import java.math.BigDecimal;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class PaymentDto {
    public Long id;

    public ApartmentRef apartment;
    public OwnerRef owner;

    public String paymentDate;
    public BigDecimal amount;
    public String method;

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class ApartmentRef { public Long id; public ApartmentRef() {} public ApartmentRef(Long id){this.id=id;} }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class OwnerRef { public Long id; public OwnerRef() {} public OwnerRef(Long id){this.id=id;} }
}
