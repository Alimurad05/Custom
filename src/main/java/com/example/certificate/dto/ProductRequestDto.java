package com.example.certificate.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ProductRequestDto {

    @NotBlank(message = "Product name is required")
    private String name;

    @NotBlank(message = "HS code is required")
    private String hsCode;

    @NotBlank(message = "Origin country is required")
    private String originCountry;

    @NotBlank(message = "Manufacturer name is required")
    private String manufacturerName;
}
