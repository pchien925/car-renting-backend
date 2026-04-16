package com.base.model;

import java.util.Date;

import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.FetchType;
import org.hibernate.annotations.ColumnDefault;

import com.base.service.id.SnowFlakeIdGenerator;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Column;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = TablePrefix.PREFIX_TABLE + "car_document")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CarDocument extends Auditable<String> {
    
    @Id
    @SnowFlakeIdGenerator
    private Long id;

    @Column(name = "image_front")
    private String imageFront;

    @Column(name = "image_back")
    private String imageBack;

    @Column(name = "expiry_date")
    private Date expiryDate;

    @Column(name = "type")
    private Integer type;

    @Column(name = "state")
    @ColumnDefault("1")
    private Integer state;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "car_id")
    private Car car;
}
