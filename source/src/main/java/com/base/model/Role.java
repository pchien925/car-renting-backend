package com.base.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.GenericGenerator;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = TablePrefix.PREFIX_TABLE + "role")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Role extends Auditable<String> {
    @Id
    @GenericGenerator(name = "idGenerator", strategy = "com.base.service.id.IdGenerator")
    @GeneratedValue(generator = "idGenerator")
    private Long id;

    private String name;
    private String description;
    private Integer kind;

    @Column(name = "is_system_role")
    private Boolean isSystemRole;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = TablePrefix.PREFIX_TABLE + "role_permission",
            joinColumns = @JoinColumn(name = "role_id", referencedColumnName = "id"),
            inverseJoinColumns = @JoinColumn(name = "permission_id", referencedColumnName = "id")
    )
    private List<Permission> permissions = new ArrayList<>();
}