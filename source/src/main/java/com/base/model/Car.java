package com.base.model;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import org.hibernate.annotations.ColumnDefault;

import com.base.service.id.SnowFlakeIdGenerator;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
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

    @Column(name = "plate_number")
    String plateNumber;

    String color;

    @Column(name = "year_produced")
    String yearProduced;

    @Column(columnDefinition = "TEXT")
    String description;

    @ColumnDefault("false")
    @Column(name = "is_driver_rent")
    Boolean isDriverRent;

    @Column(name = "fuel_consumption", precision = 19, scale = 2)
    BigDecimal fuelConsumption;

    @Column(name = "transmission_type")
    Integer transmissionType;
    
    @Column(name = "fuel_type")
    Integer fuelType;

    @Column(name = "state")
    Integer state; // 1: PENDING, 2: VERIFIED, 3: REJECTED

    @Builder.Default
    @Column(name = "rating_average")
    Double ratingAverage = 0.0;

    @Builder.Default
    @Column(name = "rating_count")
    Integer ratingCount = 0;

    @Builder.Default
    @Column(name = "rating_distribution", columnDefinition = "VARCHAR(255)")
    String ratingDistribution = "{\"1\":0,\"2\":0,\"3\":0,\"4\":0,\"5\":0}";

    @ManyToOne
    @JoinColumn(name = "model_id")
    CarModel model;

    @OneToMany(mappedBy = "car", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    List<CarPricing> carPricing = new ArrayList<>();

    @ManyToMany
    @JoinTable(
        name = TablePrefix.PREFIX_TABLE + "car_feature_map",
        joinColumns = @JoinColumn(name = "car_id"),
        inverseJoinColumns = @JoinColumn(name = "feature_id")
    )
    @Builder.Default
    List<CarFeature> features = new ArrayList<>();

    @OneToMany(mappedBy = "car", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    List<CarImage> images = new ArrayList<>();

    @OneToMany(mappedBy = "car", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    List<CarDocument> carDocuments = new ArrayList<>();

    @ManyToOne
    @JoinColumn(name = "owner_id")
    User owner;

    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "address_id", referencedColumnName = "id")
    Address address;

}
