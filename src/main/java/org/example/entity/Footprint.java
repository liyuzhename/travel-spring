package org.example.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("footprints")
public class Footprint {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private Long attractionId;

    private LocalDate visitDate;

    private String notes;

    /** 是否公开：0-私密，1-公开 */
    private Integer isPublic;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdTime;
}
