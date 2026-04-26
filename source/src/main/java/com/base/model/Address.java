package com.base.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.GenericGenerator;

@Entity
@Table(name = TablePrefix.PREFIX_TABLE + "address")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Address extends Auditable<String>{
    @Id
    @GenericGenerator(name = "idGenerator", strategy = "com.base.service.id.IdGenerator")
    @GeneratedValue(generator = "idGenerator")
    private Long id;

    @Column(name = "lat", precision = 10, scale = 7)
    private BigDecimal lat;

    @Column(name = "lon", precision = 10, scale = 7)
    private BigDecimal lon;

    @Column(name = "address")
    private String address;

    @ManyToOne
    @JoinColumn(name = "ward_id")
    private AdministrativeArea ward;

    @ManyToOne
    @JoinColumn(name = "district_id")
    private AdministrativeArea district;

    @ManyToOne
    @JoinColumn(name = "province_id")
    private AdministrativeArea province;

    @Column(name = "name")
    private String name;

    @Column(name = "phone")
    private String phone;
}