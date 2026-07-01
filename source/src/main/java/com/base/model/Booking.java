package com.base.model;

import java.math.BigDecimal;
import java.util.Date;

import com.base.service.id.SnowFlakeIdGenerator;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Column;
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
    
    @Column(name = "start_date")
    Date startDate;
    
    @Column(name = "end_date")
    Date endDate;
    
    String note;

    @Column(name = "state")
    Integer state; // 1: PENDING, 2: CONFIRMED, 3: PICKED_UP, 4: RETURNED, 5: COMPLETED, 6: CANCELLED

    @Column(name = "payment_status")
    Integer paymentStatus; // 1: UNPAID, 2: DEPOSIT_PAID, 3: FULLY_PAID, 4: REFUNDED

    @Column(name = "deposit_amount", precision = 19, scale = 2)
    BigDecimal depositAmount;
    
    @Column(name = "total_amount", precision = 19, scale = 2)
    BigDecimal totalAmount;

    @Column(name = "discount_amount", precision = 19, scale = 2)
    BigDecimal discountAmount = BigDecimal.ZERO;

    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "coupon_id")
    Coupon coupon;

    @ManyToOne
    @JoinColumn(name = "renter_id")
    User renter;

    @ManyToOne
    @JoinColumn(name = "car_id")
    Car car;

    @ManyToOne
    @JoinColumn(name = "owner_id")
    User owner;

}
