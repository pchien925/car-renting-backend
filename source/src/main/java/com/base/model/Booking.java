package com.base.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import com.base.service.id.SnowFlakeIdGenerator;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

@Entity
@Table(name = TablePrefix.PREFIX_TABLE + "booking")
@Getter
@Setter
@FieldDefaults(level = lombok.AccessLevel.PRIVATE)
public class Booking extends Auditable<String>{
    
    @Id
    @SnowFlakeIdGenerator
    Long id;
    LocalDate startDate;
    LocalDate endDate;
    String note;
    Integer bookingStatus; // 1: PENDING, 2: DEPOSITED, 3: FULL_PAID, 4: CANCELLED, 5: REFUNDED
    BigDecimal depositAmount;
    BigDecimal totalAmount;

    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "coupon_id")
    Coupon coupon;

    @ManyToOne
    @JoinColumn(name = "renter_id")
    User renter;

    @ManyToOne
    @JoinColumn(name = "car_id")
    Car car;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "booking_id")
    List<BookingHistory> bookingHistories;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "booking_id")
    List<HandoverReport> handoverReports;

    @OneToMany(mappedBy = "booking", cascade = CascadeType.ALL, orphanRemoval = true)
    List<Review> reviews;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "booking_id")
    List<Transaction> transactions;

}
