package com.base.model;

import java.time.LocalDate;

import org.hibernate.annotations.ColumnDefault;

import com.base.constant.car.CarDocumentType;
import com.base.service.id.SnowFlakeIdGenerator;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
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

    private String imageFront;

    private String imageBack;

    private LocalDate expiryDate;

    @Enumerated(EnumType.ORDINAL)
    private CarDocumentType type;

    @ColumnDefault("1")
    private Integer documentStatus;

}
