package com.base.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.GenericGenerator;

@Entity
@Table(name = TablePrefix.PREFIX_TABLE + "support_ref_type_category")
@Getter
@Setter
public class SupportRefTypeCategory extends Auditable<String> {
    @Id
    @GenericGenerator(name = "idGenerator", strategy = "com.base.service.id.IdGenerator")
    @GeneratedValue(generator = "idGenerator")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ref_type_id", nullable = false)
    private SupportRefType refType;
}