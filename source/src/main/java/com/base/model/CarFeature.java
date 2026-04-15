package com.base.model;

import java.util.Set;

import com.base.service.id.SnowFlakeIdGenerator;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import jakarta.persistence.Column;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Entity
@Table(name = TablePrefix.PREFIX_TABLE + "car_feature")
@FieldDefaults(level = AccessLevel.PRIVATE)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CarFeature extends Auditable<String> {
    
    @Id
    @SnowFlakeIdGenerator
    Long id;

    String name;

    String description;
    
    @Column(name = "logo_url")
    String logoUrl;

    @ManyToMany(mappedBy = "features")
    Set<Car> cars;

}
