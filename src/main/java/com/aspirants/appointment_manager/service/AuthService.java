package com.aspirants.appointment_manager.service;

import com.aspirants.appointment_manager.dto.*;
import com.aspirants.appointment_manager.entity.UserProfile;
import com.aspirants.appointment_manager.enums.OtpChannel;
import com.aspirants.appointment_manager.exception.InvalidRequestException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final OtpService otpService;
    private final UserService userService;
    private final JwtService jwtService;

    public AuthService(OtpService otpService, UserService userService, JwtService jwtService) {
        this.otpService = otpService;
        this.userService = userService;
        this.jwtService = jwtService;
    }

    /**
     * Send OTP to phone number or email address
     */
    public SendOtpResponse sendOtp(SendOtpRequest request) {
        OtpTarget target = resolveTarget(request.getPhoneNo(), request.getEmailId());
        otpService.generateAndSendOtp(target.recipient(), target.channel());
        return new SendOtpResponse("OTP sent successfully", 300, target.recipient());
    }

    /**
     * Verify OTP and authenticate user
     */
    @Transactional
    public VerifyOtpResponse verifyOtp(VerifyOtpRequest request) {
        OtpTarget target = resolveTarget(request.getPhoneNo(), request.getEmailId());
        otpService.verifyOtp(target.recipient(), target.channel(), request.getOtp());

        UserProfile user = target.channel() == OtpChannel.EMAIL
                ? userService.findByEmailId(target.recipient())
                : userService.findByPhoneNumber(target.recipient());
        boolean isNewUser = false;

        if (user == null) {
            String phoneNo = target.channel() == OtpChannel.PHONE ? target.recipient() : null;
            String emailId = target.channel() == OtpChannel.EMAIL ? target.recipient() : null;
            user = userService.createUserFromOtp(phoneNo, null, null, emailId);
            isNewUser = true;
        }

        // Update last login
        userService.updateLastLogin(user.getUserId());

        // Generate JWT token
        String token = jwtService.generateToken(user.getUserId(), resolvePrincipal(user));

        // Create response
        UserProfileResponse userResponse = mapToUserResponse(user);
        return new VerifyOtpResponse(token, userResponse, isNewUser);
    }

    /**
     * Map UserProfile to UserProfileResponse
     */
    private UserProfileResponse mapToUserResponse(UserProfile user) {
        AddressDTO addressDTO = null;
        if (user.getAddress() != null) {
            addressDTO = new AddressDTO(
                    user.getAddress().getAddressId(),
                    user.getAddress().getAddressLine1(),
                    user.getAddress().getAddressLine2(),
                    user.getAddress().getCity(),
                    user.getAddress().getState(),
                    user.getAddress().getCountry(),
                    user.getAddress().getPincode(),
                    user.getAddress().getLatitude(),
                    user.getAddress().getLongitude(),
                    user.getAddress().getType());
        }

        return new UserProfileResponse(
                user.getUserId(),
                user.getFirstName(),
                user.getLastName(),
                user.getEmailId(),
                user.getPhoneNo(),
                user.getBirthDate(),
                user.getGender(),
                addressDTO,
                user.getCreatedAt(),
                user.getIsActive());
    }

    private OtpTarget resolveTarget(String phoneNo, String emailId) {
        if (hasText(phoneNo)) {
            return new OtpTarget(phoneNo.trim(), OtpChannel.PHONE);
        }

        if (hasText(emailId)) {
            return new OtpTarget(emailId.trim().toLowerCase(), OtpChannel.EMAIL);
        }

        throw new InvalidRequestException("Either phoneNo or emailId is required");
    }

    private boolean hasText(String value) {
        return value != null && !value.trim().isEmpty();
    }

    private String resolvePrincipal(UserProfile user) {
        if (hasText(user.getPhoneNo())) {
            return user.getPhoneNo().trim();
        }
        return user.getEmailId() != null ? user.getEmailId().trim().toLowerCase() : null;
    }

    private record OtpTarget(String recipient, OtpChannel channel) {
    }
}
