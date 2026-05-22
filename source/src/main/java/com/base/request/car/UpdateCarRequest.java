package com.base.request.car;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import com.base.validation.CarFuelType;
import com.base.validation.CarTransmissionType;
import com.base.request.address.CreateAddressRequest;
import lombok.Getter;

import java.math.BigDecimal;
import java.util.List;

@Getter
public class UpdateCarRequest {

    @NotNull(message = "Id cannot be null")
    private Long id;

    @Size(max = 50, message = "Plate number must be less than or equal to 50 characters")
    private String plateNumber;

    @Size(max = 50, message = "Color must be less than or equal to 50 characters")
    private String color;

    @Size(max = 10, message = "Year produced must be less than or equal to 10 characters")
    private String yearProduced;

    @Size(max = 1000, message = "Description must be less than or equal to 1000 characters")
    private String description;

    @Digits(integer = 17, fraction = 2, message = "Fuel consumption must be a valid decimal number")
    private BigDecimal fuelConsumption;

    @CarTransmissionType
    private Integer transmissionType;

    @CarFuelType
    private Integer fuelType;

    private Boolean isDriverRent;

    private Long modelId;

    @Valid
    private List<CreateCarDocumentRequest> carDocuments;

    @Valid
    private List<CreateCarImageRequest> images;

    private List<Long> features;

    @Valid
    private CreateCarPricingForCarRequest pricing;

    private Integer status;

    @Valid
    private CreateAddressRequest address;
}

