package com.base.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.GenericGenerator;

@Entity
@Table(name = TablePrefix.PREFIX_TABLE + "support_ref_type")
@Getter
@Setter
public class SupportRefType extends Auditable<String> {
    @Id
    @GenericGenerator(name = "idGenerator", strategy = "com.base.service.id.IdGenerator")
    @GeneratedValue(generator = "idGenerator")
    private Long id;

    @Column(name = "entity_name", nullable = false, unique = true)
    private String entityName;

    @Column(name = "display_name", nullable = false)
    private String displayName;
}