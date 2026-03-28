package com.aspirants.appointment_manager.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.AssertTrue;

public class VerifyOtpRequest {

    @Pattern(regexp = "^[0-9]{10}$", message = "Phone number must be 10 digits")
    private String phoneNo;

    @NotBlank(message = "OTP is required")
    @Size(min = 6, max = 6, message = "OTP must be 6 digits")
    @Pattern(regexp = "^[0-9]{6}$", message = "OTP must contain only digits")
    private String otp;

    @Email(message = "Invalid email format")
    @Size(max = 100, message = "Email must not exceed 100 characters")
    private String emailId;

    public VerifyOtpRequest() {
    }

    public VerifyOtpRequest(String phoneNo, String otp) {
        this.phoneNo = phoneNo;
        this.otp = otp;
    }

    public VerifyOtpRequest(String phoneNo, String otp, String emailId) {
        this.phoneNo = phoneNo;
        this.otp = otp;
        this.emailId = emailId;
    }

    public String getPhoneNo() {
        return phoneNo;
    }

    public void setPhoneNo(String phoneNo) {
        this.phoneNo = phoneNo;
    }

    public String getOtp() {
        return otp;
    }

    public void setOtp(String otp) {
        this.otp = otp;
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
