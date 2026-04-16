package com.base.model;

import java.util.List;

import com.base.service.id.SnowFlakeIdGenerator;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

@Entity
@Table(name = TablePrefix.PREFIX_TABLE + "handover_report")
@Getter
@Setter
@FieldDefaults(level = lombok.AccessLevel.PRIVATE)
public class HandoverReport extends Auditable<String> {
    
    @Id
    @SnowFlakeIdGenerator
    Long id;
    Integer reportType; // 1: PICK_UP, 2: RETURN
    Integer odometer;
    Integer fuelLevel;
    String note;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "report_id")
    List<HandoverImage> images;

}
