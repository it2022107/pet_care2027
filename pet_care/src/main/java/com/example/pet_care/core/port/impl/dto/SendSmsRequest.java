package com.example.pet_care.core.port.impl.dto;

/**
 *
 * Send Sms Request DTO
 *
 */

public record SendSmsRequest(String e164, String content) {
}
