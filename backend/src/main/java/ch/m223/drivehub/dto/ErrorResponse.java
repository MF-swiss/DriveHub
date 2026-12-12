package ch.m223.drivehub.dto;

import java.util.Map;

public record ErrorResponse(int status, String message, Map<String, String> errors) {
}
