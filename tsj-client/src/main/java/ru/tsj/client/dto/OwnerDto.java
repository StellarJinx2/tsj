package ru.tsj.client.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class OwnerDto {
    public Long id;
    public String fullName;
    public String phone;
    public String email;

    @Override
    public String toString() {
        return fullName;
    }
}
