package com.base.model;

import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.GenericGenerator;

import jakarta.persistence.*;

@Entity
@Table(name = TablePrefix.PREFIX_TABLE + "setting")
@Getter
@Setter
public class Setting extends Auditable<String>{
    @Id
    @GenericGenerator(name = "idGenerator", strategy = "com.base.service.id.IdGenerator")
    @GeneratedValue(generator = "idGenerator")
    private Long id;

    @Column(name = "group_name")
    private String groupName;

    @Column(name = "key_name", unique = true)
    private String keyName;

    @Column(name = "value_data", columnDefinition = "text")
    private String valueData;

    @Column(name = "data_type")
    private String dataType; // int, string, boolean, double, richText, json, date, image, array

    @Column(name = "is_system")
    private Boolean isSystem;
}
