package com.base.model;

import java.util.Set;

import com.base.service.id.SnowFlakeIdGenerator;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

@Entity
@Table(name = TablePrefix.PREFIX_TABLE + "car_feature")
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CarFeature extends Auditable<String> {
    
    @Id
    @SnowFlakeIdGenerator
    Long id;

    String name;

    String description;
    
    String logoUrl;

    @ManyToMany(mappedBy = "features")
    Set<Car> cars;

}
