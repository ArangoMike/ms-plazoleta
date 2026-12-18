package com.pragma.plazoleta.foodcourt.domain.spi;

public interface INotificationPort {
    void sendSms(String phoneNumber, String message);
}
