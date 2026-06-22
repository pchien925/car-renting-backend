package com.base.dto.supportTicket;

import com.base.dto.category.CategoryDto;
import com.base.dto.supportRefType.SupportRefTypeDto;
import com.base.dto.user.UserDto;
import com.base.validation.JsonWebString;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

@Getter
@Setter
public class SupportTicketDto {
    @JsonWebString
    private Long id;
    private String title;
    private String description;
    private Integer state;
    private CategoryDto category;
    private SupportRefTypeDto refType;
    @JsonWebString
    private Long refId;
    private UserDto creatorUser;
    private UserDto assignedStaff;
    private Date createdDate;
}