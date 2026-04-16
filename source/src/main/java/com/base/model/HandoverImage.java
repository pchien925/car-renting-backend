package com.base.model;

import com.base.service.id.SnowFlakeIdGenerator;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Column;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

@Entity
@Table(name = TablePrefix.PREFIX_TABLE + "handover_image")
@Getter
@Setter
@FieldDefaults(level = lombok.AccessLevel.PRIVATE)
public class HandoverImage extends Auditable<String> {

    @Id
    @SnowFlakeIdGenerator
    Long id;
    String description;

    @Column(name = "image_url")
    String imageUrl;

}
