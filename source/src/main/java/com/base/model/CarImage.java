package com.base.model;

import com.base.service.id.SnowFlakeIdGenerator;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = TablePrefix.PREFIX_TABLE + "car_images")
@Getter
@Setter
@Builder
public class CarImage extends Auditable<String> {

    @Id
    @SnowFlakeIdGenerator
    private Long id;

    private String imageUrl;

    private Boolean isThumbnail;

}
