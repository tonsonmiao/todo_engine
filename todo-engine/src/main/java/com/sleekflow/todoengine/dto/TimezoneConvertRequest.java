package com.sleekflow.todoengine.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * Timezone conversion request DTO
 */
@Data
@Schema(description = "Timezone conversion request", 
        example = "{\"timestamp\": \"2024-12-31T15:30:00Z\", \"direction\": \"toUser\"}")
public class TimezoneConvertRequest {
    
    @Schema(description = "Timestamp to convert (UTC format for toUser, local format for toUTC)", 
            example = "2024-12-31T15:30:00Z")
    private String timestamp;
    
    @Schema(description = "Conversion direction: 'toUser' converts UTC to user timezone, 'toUTC' converts user timezone to UTC", 
            example = "toUser", 
            allowableValues = {"toUser", "toUTC"})
    private String direction;
}
