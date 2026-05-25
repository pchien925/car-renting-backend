package com.base.request.car;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import com.base.validation.CarFuelType;
import com.base.validation.CarTransmissionType;
import com.base.request.address.CreateAddressRequest;
import lombok.Getter;

import java.math.BigDecimal;
import java.util.List;

@Getter
public class CreateCarRequest {

    @NotBlank(message = "Plate number cannot be blank")
    @Size(max = 50, message = "Plate number must be less than or equal to 50 characters")
    private String plateNumber;

    @NotBlank(message = "Color cannot be blank")
    @Size(max = 50, message = "Color must be less than or equal to 50 characters")
    private String color;

    @NotBlank(message = "Year produced cannot be blank")
    @Size(max = 10, message = "Year produced must be less than or equal to 10 characters")
    private String yearProduced;

    @Size(max = 1000, message = "Description must be less than or equal to 1000 characters")
    private String description;

    @NotNull(message = "Fuel consumption cannot be null")
    @Digits(integer = 17, fraction = 2, message = "Fuel consumption must be a valid decimal number")
    private BigDecimal fuelConsumption;

    @NotNull(message = "Transmission type cannot be null")
    @CarTransmissionType
    private Integer transmissionType;

    @NotNull(message = "Fuel type cannot be null")
    @CarFuelType
    private Integer fuelType;

    @NotNull(message = "Driver rent flag cannot be null")
    private Boolean isDriverRent;

    @NotNull(message = "Model id cannot be null")
    private Long modelId;

    @Valid
    @NotEmpty(message = "Car documents cannot be empty")
    private List<CreateCarDocumentRequest> carDocuments;

    @Valid
    @NotEmpty(message = "Images cannot be empty")
    private List<CreateCarImageRequest> images;

    @NotEmpty(message = "Features cannot be empty")
    private List<Long> features;

    @Valid
    @NotNull(message = "Pricing cannot be null")
    private CreateCarPricingForCarRequest pricing;

    @Valid
    @NotNull(message = "Address cannot be null")
    private CreateAddressRequest address;
}
