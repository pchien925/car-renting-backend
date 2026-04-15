package com.base.model;

import com.base.service.id.SnowFlakeIdGenerator;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = TablePrefix.PREFIX_TABLE + "car_model")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CarModel extends Auditable<String> {
    
    @Id
    @SnowFlakeIdGenerator
    private Long id;

    private String name;
    
    @Column(name = "seat_count")
    private Integer seatCount;

    @Column(name = "image_url")
    private String imageUrl;

    @ManyToOne
    @JoinColumn(name = "brand_id")
    private CarBrand brand;


}
