package com.dmcustoms.app.dto;

import java.util.Map;

public record ValidationErrorResponse(Integer statusCode, String message, Map<String, String> errors) {
}
