package com.base.model;

import com.base.service.id.SnowFlakeIdGenerator;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.Date;

@Entity
@Table(name = TablePrefix.PREFIX_TABLE + "car_calendar_exception")
@FieldDefaults(level = AccessLevel.PRIVATE)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CarCalendarException extends Auditable<String> {

    @Id
    @SnowFlakeIdGenerator
    Long id;

    @Column(name = "start_date")
    Date startDate;

    @Column(name = "end_date")
    Date endDate;

    String reason;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "car_id")
    Car car;

}
