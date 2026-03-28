package com.aspirants.appointment_manager.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.AssertTrue;

public class SendOtpRequest {

    @Pattern(regexp = "^[0-9]{10}$", message = "Phone number must be 10 digits")
    private String phoneNo;

    @Email(message = "Invalid email format")
    private String emailId;

    public SendOtpRequest() {
    }

    public SendOtpRequest(String phoneNo) {
        this.phoneNo = phoneNo;
    }

    public String getPhoneNo() {
        return phoneNo;
    }

    public void setPhoneNo(String phoneNo) {
        this.phoneNo = phoneNo;
    }

    public String getEmailId() {
        return emailId;
    }

    public void setEmailId(String emailId) {
        this.emailId = emailId;
    }

    @AssertTrue(message = "Either phoneNo or emailId is required")
    public boolean isContactProvided() {
        return hasText(phoneNo) || hasText(emailId);
    }

    private boolean hasText(String value) {
        return value != null && !value.trim().isEmpty();
    }
}
