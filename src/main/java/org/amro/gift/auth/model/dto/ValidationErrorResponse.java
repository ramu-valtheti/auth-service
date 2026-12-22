package org.amro.gift.auth.model.dto;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public record ValidationErrorResponse(
        LocalDateTime timestamp,
        int status,
        Map<String, List<String>> errors
) {
}
