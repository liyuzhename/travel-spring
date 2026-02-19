package org.example.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

@Data
public class FootprintRequest {

    @NotNull(message = "景点ID不能为空")
    private Long attractionId;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate visitDate;

    private String notes;

    /** 是否公开：0-私密，1-公开，默认公开 */
    private Integer isPublic = 1;
}
