package com.base.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.GenericGenerator;

@Entity
@Table(name = TablePrefix.PREFIX_TABLE + "car_document_log")
@Getter
@Setter
public class CarDocumentLog extends Auditable<String> {
    @Id
    @GenericGenerator(name = "idGenerator", strategy = "com.base.service.id.IdGenerator")
    @GeneratedValue(generator = "idGenerator")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "car_document_id")
    private CarDocument carDocument;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "change_by_id")
    private User changeBy;

    @Column(name = "reason", columnDefinition = "TEXT")
    private String reason;

    @Column(name = "state")
    private Integer state;
}

