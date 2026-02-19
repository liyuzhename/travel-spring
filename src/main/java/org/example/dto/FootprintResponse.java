package org.example.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class FootprintResponse {

    private Long id;

    private Long userId;

    private String userNickname;

    private Long attractionId;

    private String attractionName;

    private String attractionImage;

    private String cityName;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate visitDate;

    private String notes;

    private Integer isPublic;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdTime;
}
