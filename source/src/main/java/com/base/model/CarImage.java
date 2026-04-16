package com.base.model;

import com.base.service.id.SnowFlakeIdGenerator;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.*;

@Entity
@Table(name = TablePrefix.PREFIX_TABLE + "car_image")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CarImage extends Auditable<String> {
    @Id
    @SnowFlakeIdGenerator
    private Long id;

    @Column(name = "image_url")
    private String imageUrl;

    @Column(name = "is_thumbnail")
    private Boolean isThumbnail;

}
