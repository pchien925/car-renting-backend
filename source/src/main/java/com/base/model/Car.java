package com.base.model;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.GenericGenerator;

import com.base.service.id.SnowFlakeIdGenerator;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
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

    String description;

    @ColumnDefault("false")
    @Column(name = "is_driver_rent")
    Boolean isDriverRent;

    @Column(name = "fuel_consumption")
    BigDecimal fuelConsumption;

    @Column(name = "transmission_type")
    Integer transmissionType;
    
    @Column(name = "fuel_type")
    Integer fuelType;

    @ManyToOne
    @JoinColumn(name = "model_id")
    CarModel model;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "car_id")
    @Builder.Default
    List<CarPricing> carPricing = new ArrayList<>();

    @ManyToMany
    @JoinTable(
        name = TablePrefix.PREFIX_TABLE + "car_feature_map",
        joinColumns = @JoinColumn(name = "car_id"),
        inverseJoinColumns = @JoinColumn(name = "feature_id")
    )
    @Builder.Default
    Set<CarFeature> features = new HashSet<>();

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "car_id")
    @Builder.Default
    List<CarImage> images = new ArrayList<>();

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "car_id")
    List<CarDocument> carDocuments = new ArrayList<>();

    @ManyToOne
    @JoinColumn(name = "owner_id")
    User owner;

    @OneToMany(mappedBy = "car", cascade = CascadeType.ALL, orphanRemoval = true)
    List<Booking> bookings;
    
}
