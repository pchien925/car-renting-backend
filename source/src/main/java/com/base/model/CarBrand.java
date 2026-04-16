package com.base.model;

import java.util.List;

import com.base.service.id.SnowFlakeIdGenerator;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = TablePrefix.PREFIX_TABLE + "car_brand")
@Getter
@Setter
public class CarBrand extends Auditable<String> {

    @Id
    @SnowFlakeIdGenerator
    private Long id;

    private String name;
    
    @Column(name = "logo_url")
    private String logoUrl;

    private String description;

    @OneToMany(mappedBy = "brand", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<CarModel> carModels;
}
