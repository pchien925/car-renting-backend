package com.base.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.GenericGenerator;

@Entity
@Table(name = TablePrefix.PREFIX_TABLE + "permission")
@Getter
@Setter
public class Permission extends Auditable<String> {
    @Id
    @GenericGenerator(name = "idGenerator", strategy = "com.base.service.id.IdGenerator")
    @GeneratedValue(generator = "idGenerator")
    private Long id;

    @Column(name = "name", unique =  true)
    private String name;

    @Column(name = "action")
    private String action;

    @Column(name = "description")
    private String description;

    @Column(name = "name_group")
    private String nameGroup;

    @Column(name = "p_code")
    private String pCode;
}
