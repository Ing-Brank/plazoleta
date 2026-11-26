package com.plazoleta.plazoleta.domain.spi;

/** Puerto de salida hacia el microservicio mensajeria. */
public interface INotificationPort {

    void sendSms(String phone, String message);
}
