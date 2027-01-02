package com.example.pet_care.core.port;

public interface SmsNotificationPort {

    boolean sendSms(final String e164, final String content);

}
