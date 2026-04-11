package com.base.model;

import com.base.service.id.SnowFlakeIdGenerator;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = TablePrefix.PREFIX_TABLE + "car_models")
@Data
public class CarModel extends Auditable<String> {
    
    @Id
    @SnowFlakeIdGenerator
    private Long id;

    private String name;
    
    private String seatCount;

    @ManyToOne
    @JoinColumn(name = "brand_id")
    private CarBrand brand;


}
