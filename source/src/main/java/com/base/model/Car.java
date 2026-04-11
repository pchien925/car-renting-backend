package com.base.model;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.hibernate.annotations.ColumnDefault;

import com.base.constant.car.CarFuelType;
import com.base.constant.car.CarTransmissionType;
import com.base.service.id.SnowFlakeIdGenerator;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

@Entity
@Table(name = TablePrefix.PREFIX_TABLE + "car")
@Getter
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Car extends Auditable<String> {
    
    @Id
    @SnowFlakeIdGenerator
    Long id;

    String plateNumber;

    String color;

    String yearProduced;

    String description;

    @ColumnDefault("false")
    Boolean isDriverRent;

    BigDecimal fuelConsumption;

    @Enumerated(EnumType.ORDINAL)
    CarTransmissionType transmissionType;
    
    @Enumerated(EnumType.ORDINAL)
    CarFuelType fuelType;

    @ManyToOne
    @JoinColumn(name = "model_id")
    CarModel model;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "car_id")
    List<CarPricing> carPricing = new ArrayList<>();

    @ManyToMany
    @JoinTable(
        name = TablePrefix.PREFIX_TABLE + "car_feature_map",
        joinColumns = @JoinColumn(name = "car_id"),
        inverseJoinColumns = @JoinColumn(name = "feature_id")
    )
    Set<CarFeature> features = new HashSet<>();

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "car_id")
    List<CarImage> images = new ArrayList<>();

    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "car_document_id")
    CarDocument carDocument;

    @ManyToOne
    @JoinColumn(name = "owner_id")
    User owner;
    
}
