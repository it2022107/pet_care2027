package com.example.pet_care.core.port.impl;


import com.example.pet_care.config.RestApiConfig;
import com.example.pet_care.core.port.SmsNotificationPort;
import com.example.pet_care.core.port.impl.dto.SendSmsRequest;
import com.example.pet_care.core.port.impl.dto.SendSmsResult;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

/**
 * Implementation class for {@link SmsNotificationPort} creates http request to be sent to Sms service (port 8081 for now)!!!!!! CHANGEEEEEE
 */


@Service
public class SmsNotificationPortImpl implements SmsNotificationPort {

    @SuppressWarnings("removal")
    private final RestTemplate restTemplate;

    @SuppressWarnings("removal")
    public SmsNotificationPortImpl(RestTemplate restTemplate) {
        if (restTemplate == null) {throw new NullPointerException("restTemplate must not be null");}
        this.restTemplate = restTemplate;
    }


    @Override
    public boolean sendSms(String e164, String content) {
        if (e164 == null) {throw new NullPointerException("e164 and content must not be null");}
        if (content == null) {throw new NullPointerException("content must not be null");}
        if (e164.isBlank()) {throw new NullPointerException("e164 is blank");}
        if (content.isBlank()) {throw new NullPointerException("content is blank");}

        //HTTP HEADERS
        //--------------------------------------------------------------------------------------//

        final HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        //BODY
        //-------------------------------------------------------------------------------------//
        final SendSmsRequest body = new SendSmsRequest(e164, content);
        final String baseUrl = RestApiConfig.BASE_URL;
        final String url =baseUrl +"api/v1//sms";
        final HttpEntity<SendSmsRequest> entity = new HttpEntity<>(body, headers);
        @SuppressWarnings("removal")
        final ResponseEntity<SendSmsResult> response = restTemplate.postForEntity(url, entity, SendSmsResult.class);

        if (response.getStatusCode().is2xxSuccessful()) {
            final SendSmsResult sendSmsResult = response.getBody();
            if (sendSmsResult == null) {throw new NullPointerException("sendSmsResult is null");}
            return sendSmsResult.sent();
        }


        throw new RuntimeException("External service responded with an error" + response.getStatusCode());
    }
}
