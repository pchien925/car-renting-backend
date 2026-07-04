package com.base.model;

import org.hibernate.annotations.ColumnDefault;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.GenericGenerator;

import java.util.Date;
import java.util.List;

@Entity
@Table(name = TablePrefix.PREFIX_TABLE + "user")
@Getter
@Setter
public class User extends Auditable<String>{
    @Id
    @GenericGenerator(name = "idGenerator", strategy = "com.base.service.id.IdGenerator")
    @GeneratedValue(generator = "idGenerator")
    private Long id;

    @Column(name = "full_name")
    private String fullName;

    private String phone;
    private String bio;

    @Column(name = "birthday")
    private Date birthday;

    @Column(name = "avatar_url")
    private String avatarUrl;

    private Integer gender; // 1: male, 2: female, 3: other
    private Integer kind;   // 1: admin, 2: staff, 3: owner, 4: renter

    @ColumnDefault("0.0")
    @Column(name = "rating_average")
    private Double ratingAverage = 0.0;

    @ColumnDefault("0")
    @Column(name = "rating_count")
    private Integer ratingCount = 0;

    @ColumnDefault("0")
    @Column(name = "total_booking")
    private Integer totalBooking = 0;

    @ColumnDefault("{\"1\":0,\"2\":0,\"3\":0,\"4\":0,\"5\":0}")
    @Column(name = "rating_distribution", columnDefinition = "VARCHAR(255)")
    private String ratingDistribution = "{\"1\":0,\"2\":0,\"3\":0,\"4\":0,\"5\":0}";

    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "account_id")
    private Account account;

    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "address_id", referencedColumnName = "id")
    private Address address;

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<UserIdentification> identifications;
}
