package com.base.model;

import java.time.LocalDate;

import com.base.service.id.SnowFlakeIdGenerator;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;

@Entity
@Table(name = TablePrefix.PREFIX_TABLE + "car_calendar_exception")
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class CarCalendarException {
    
    @Id
    @SnowFlakeIdGenerator
    Long id;

    LocalDate startDate;

    LocalDate endDate;

    String reason;

    @ManyToOne()
    @JoinColumn(name = "car_id")
    Car car;

}
