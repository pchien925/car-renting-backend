package com.base.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.GenericGenerator;
import com.base.constant.BaseConstant;

@Entity
@Table(name = TablePrefix.PREFIX_TABLE + "support_ticket")
@Getter
@Setter
public class SupportTicket extends Auditable<String> {
    @Id
    @GenericGenerator(name = "idGenerator", strategy = "com.base.service.id.IdGenerator")
    @GeneratedValue(generator = "idGenerator")
    private Long id;

    @Column(name = "title", nullable = false)
    private String title;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "state", nullable = false)
    private Integer state = BaseConstant.SUPPORT_TICKET_STATE_OPEN;

    @ManyToOne
    @JoinColumn(name = "category_id")
    private Category category;

    @ManyToOne
    @JoinColumn(name = "ref_type_id")
    private SupportRefType refType;

    @Column(name = "ref_id")
    private Long refId;

    @ManyToOne
    @JoinColumn(name = "creator_user_id")
    private User creatorUser;

    @ManyToOne
    @JoinColumn(name = "assigned_staff_id")
    private User assignedStaff;
}