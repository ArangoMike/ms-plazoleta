package com.pragma.plazoleta.foodcourt.infrastructure.out.client.adapter;

import com.pragma.plazoleta.foodcourt.domain.spi.INotificationPort;
import com.pragma.plazoleta.foodcourt.infrastructure.exception.MessagingServiceUnavailableException;
import com.pragma.plazoleta.foodcourt.infrastructure.out.client.dto.SmsClientRequestDto;
import lombok.RequiredArgsConstructor;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@RequiredArgsConstructor
public class MessagingRestClientAdapter implements INotificationPort {

    private static final String SMS_PATH = "/api/v1/sms";

    private final RestClient messagingRestClient;

    @Override
    public void sendSms(String phoneNumber, String message) {
        try {
            messagingRestClient.post()
                    .uri(SMS_PATH)
                    .body(new SmsClientRequestDto(phoneNumber, message))
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientException ex) {
            throw new MessagingServiceUnavailableException(ex);
        }
    }
}
