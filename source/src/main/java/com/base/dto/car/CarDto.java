package com.base.dto.car;

import com.base.dto.address.AddressDto;
import com.base.dto.carDocument.CarDocumentDto;
import com.base.dto.carFeature.CarFeatureDto;
import com.base.dto.carImage.CarImageDto;
import com.base.dto.carModel.CarModelDto;
import com.base.dto.carPricing.CarPricingDto;
import com.base.dto.user.UserDto;
import com.base.validation.JsonWebString;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Getter
@Setter
public class CarDto {
	@JsonWebString
	private Long id;

	private String plateNumber;

	private String color;

	private String yearProduced;

	private String description;

	private Boolean isDriverRent;

	private BigDecimal fuelConsumption;

	private Integer transmissionType;

	private Integer fuelType;

	private CarModelDto model;

	private UserDto owner;

	private List<CarImageDto> images;

	private List<CarDocumentDto> carDocuments;

	private List<CarPricingDto> carPricing;

	private List<CarFeatureDto> features;

	private Integer state;

	private Double ratingAverage;

	private Integer ratingCount;

	private String ratingDistribution;

	private AddressDto address;
}

