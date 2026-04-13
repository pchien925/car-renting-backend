package com.base.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.GenericGenerator;

@Entity
@Table(name = TablePrefix.PREFIX_TABLE + "administrative_area")
@Getter
@Setter
public class AdministrativeArea extends Auditable<String> {
    @Id
    @GenericGenerator(name = "idGenerator", strategy = "com.base.service.id.IdGenerator")
    @GeneratedValue(generator = "idGenerator")
    private Long id;

    @Column(name = "name")
    private String name;

    @Column(name = "postal_code")
    private String postalCode;

    @Column(name = "kind")
    private Integer kind;

    @ManyToOne
    @JoinColumn(name = "parent_id")
    private AdministrativeArea parent;
}
