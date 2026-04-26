package com.base.model;

import com.base.service.id.SnowFlakeIdGenerator;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.FetchType;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

@Entity
@Table(name = TablePrefix.PREFIX_TABLE + "booking_history")
@Getter
@Setter
@FieldDefaults(level = lombok.AccessLevel.PRIVATE)
public class BookingHistory extends Auditable<String> {
    
    @Id
    @SnowFlakeIdGenerator
    Long id;
    Integer state; // 1: PENDING, 2: CONFIRMED, 3: PICKED_UP, 4: RETURNED, 5: CANCELLED, 6: COMPLETED
    String reason;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "booking_id")
    Booking booking;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "change_by_id")
    User changeBy;
}
