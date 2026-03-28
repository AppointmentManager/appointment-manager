package com.aspirants.appointment_manager.dto;

public class SendOtpResponse {

    private String message;
    private Integer expiresIn; // in seconds
    private String deliveryTarget;

    public SendOtpResponse() {
    }

    public SendOtpResponse(String message, Integer expiresIn, String deliveryTarget) {
        this.message = message;
        this.expiresIn = expiresIn;
        this.deliveryTarget = deliveryTarget;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Integer getExpiresIn() {
        return expiresIn;
    }

    public void setExpiresIn(Integer expiresIn) {
        this.expiresIn = expiresIn;
    }

    public String getDeliveryTarget() {
        return deliveryTarget;
    }

    public void setDeliveryTarget(String deliveryTarget) {
        this.deliveryTarget = deliveryTarget;
    }
}
