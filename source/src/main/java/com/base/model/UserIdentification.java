package com.base.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.GenericGenerator;

import java.util.Date;
import java.util.List;

@Entity
@Table(name = TablePrefix.PREFIX_TABLE + "user_identification")
@Getter
@Setter
public class UserIdentification extends Auditable<String> {
    @Id
    @GenericGenerator(name = "idGenerator", strategy = "com.base.service.id.IdGenerator")
    @GeneratedValue(generator = "idGenerator")
    private Long id;

    @Column(name = "number")
    private String number;

    @Column(name = "type")
    private Integer type;

    @Column(name = "full_name")
    private String fullName;

    @Column(name = "dob")
    private Date dob;

    @Column(name = "image_front", columnDefinition = "TEXT")
    private String imageFront;

    @Column(name = "image_back", columnDefinition = "TEXT")
    private String imageBack;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "verified_by_id")
    private User verifiedBy;

    @Column(name = "expiry_date")
    private Date expiryDate;

    @Column(name = "state")
    private Integer state;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @OneToMany(mappedBy = "userIdentification", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<UserIdentificationLog> logs;
}

