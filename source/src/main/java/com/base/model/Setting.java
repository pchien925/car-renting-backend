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

    private String groupName;

    @Column(unique = true)
    private String keyName;

    @Column(columnDefinition = "text")
    private String valueData;

    private String dataType; // int, string, boolean, double, richText, json, date, image, array

    private Boolean isSystem;
}
