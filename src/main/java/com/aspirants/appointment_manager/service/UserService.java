package com.aspirants.appointment_manager.service;

import com.aspirants.appointment_manager.dto.AddressDTO;
import com.aspirants.appointment_manager.dto.UserProfileRequest;
import com.aspirants.appointment_manager.dto.UserProfileResponse;
import com.aspirants.appointment_manager.entity.Address;
import com.aspirants.appointment_manager.entity.UserProfile;
import com.aspirants.appointment_manager.exception.DuplicateResourceException;
import com.aspirants.appointment_manager.exception.ResourceNotFoundException;
import com.aspirants.appointment_manager.repository.AddressRepository;
import com.aspirants.appointment_manager.repository.UserProfileRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@Transactional
public class UserService {

    private final UserProfileRepository userRepository;
    private final AddressRepository addressRepository;

    public UserService(UserProfileRepository userRepository, AddressRepository addressRepository) {
        this.userRepository = userRepository;
        this.addressRepository = addressRepository;
    }

    public UserProfileResponse createUser(UserProfileRequest request) {
        String normalizedEmail = normalizeEmail(request.getEmailId());
        String normalizedPhone = normalizePhone(request.getPhoneNo());

        if (hasText(normalizedEmail) && userRepository.existsByEmailId(normalizedEmail)) {
            throw new DuplicateResourceException("User", "emailId", normalizedEmail);
        }
        if (hasText(normalizedPhone) && userRepository.existsByPhoneNo(normalizedPhone)) {
            throw new DuplicateResourceException("User", "phoneNo", normalizedPhone);
        }

        Address address = mapToAddressEntity(request.getAddress());
        address = addressRepository.save(address);

        UserProfile user = new UserProfile();
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setEmailId(normalizedEmail);
        user.setPhoneNo(normalizedPhone);
        user.setBirthDate(request.getBirthDate());
        user.setGender(request.getGender());
        user.setAddress(address);
        user.setIsActive(true);

        UserProfile savedUser = userRepository.save(user);
        return mapToResponse(savedUser);
    }

    @Transactional(readOnly = true)
    public UserProfileResponse getUserById(Long id) {
        UserProfile user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", id));
        return mapToResponse(user);
    }

    @Transactional(readOnly = true)
    public List<UserProfileResponse> getAllUsers() {
        return userRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public UserProfileResponse updateUser(Long id, UserProfileRequest request) {
        UserProfile user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", id));

        String normalizedEmail = normalizeEmail(request.getEmailId());
        String normalizedPhone = normalizePhone(request.getPhoneNo());
        String currentEmail = normalizeEmail(user.getEmailId());
        String currentPhone = normalizePhone(user.getPhoneNo());

        if (!Objects.equals(currentEmail, normalizedEmail)
                && hasText(normalizedEmail)
                && userRepository.existsByEmailId(normalizedEmail)) {
            throw new DuplicateResourceException("User", "emailId", normalizedEmail);
        }
        if (!Objects.equals(currentPhone, normalizedPhone)
                && hasText(normalizedPhone)
                && userRepository.existsByPhoneNo(normalizedPhone)) {
            throw new DuplicateResourceException("User", "phoneNo", normalizedPhone);
        }

        // Update existing address or create one for OTP-created users
        if (user.getAddress() == null) {
            Address newAddress = mapToAddressEntity(request.getAddress());
            user.setAddress(addressRepository.save(newAddress));
        } else {
            updateAddress(user.getAddress(), request.getAddress());
        }

        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setEmailId(normalizedEmail);
        user.setPhoneNo(normalizedPhone);
        user.setBirthDate(request.getBirthDate());
        user.setGender(request.getGender());

        UserProfile updatedUser = userRepository.save(user);
        return mapToResponse(updatedUser);
    }

    public void deleteUser(Long id) {
        UserProfile user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", id));

        user.setIsActive(false);
        userRepository.save(user);
    }

    /**
     * Find user by phone number
     */
    @Transactional(readOnly = true)
    public UserProfile findByPhoneNumber(String phoneNo) {
        return userRepository.findByPhoneNo(phoneNo).orElse(null);
    }

    /**
     * Find user by email ID
     */
    @Transactional(readOnly = true)
    public UserProfile findByEmailId(String emailId) {
        return userRepository.findByEmailId(emailId).orElse(null);
    }

    /**
     * Create user from OTP verification (for new users)
     */
    public UserProfile createUserFromOtp(String phoneNo, String firstName, String lastName, String emailId) {
        String normalizedPhone = normalizePhone(phoneNo);
        String normalizedEmail = normalizeEmail(emailId);

        // Check if user already exists
        if (hasText(normalizedPhone) && userRepository.existsByPhoneNo(normalizedPhone)) {
            throw new DuplicateResourceException("User", "phoneNo", normalizedPhone);
        }
        if (hasText(normalizedEmail) && userRepository.existsByEmailId(normalizedEmail)) {
            throw new DuplicateResourceException("User", "emailId", normalizedEmail);
        }

        UserProfile user = new UserProfile();
        user.setPhoneNo(normalizedPhone);
        user.setFirstName(firstName != null ? firstName : "User");
        user.setLastName(lastName != null ? lastName : "");
        user.setEmailId(normalizedEmail);
        user.setIsActive(true);
        user.setIsPhoneVerified(hasText(normalizedPhone));

        return userRepository.save(user);
    }

    /**
     * Update last login timestamp
     */
    public void updateLastLogin(Long userId) {
        UserProfile user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));
        user.setLastLoginAt(java.time.LocalDateTime.now());
        userRepository.save(user);
    }

    private Address mapToAddressEntity(AddressDTO dto) {
        Address address = new Address();
        address.setAddressLine1(dto.getAddressLine1());
        address.setAddressLine2(dto.getAddressLine2());
        address.setCity(dto.getCity());
        address.setState(dto.getState());
        address.setCountry(dto.getCountry());
        address.setPincode(dto.getPincode());
        address.setLatitude(dto.getLatitude());
        address.setLongitude(dto.getLongitude());
        address.setType(dto.getType());
        return address;
    }

    private void updateAddress(Address address, AddressDTO dto) {
        address.setAddressLine1(dto.getAddressLine1());
        address.setAddressLine2(dto.getAddressLine2());
        address.setCity(dto.getCity());
        address.setState(dto.getState());
        address.setCountry(dto.getCountry());
        address.setPincode(dto.getPincode());
        address.setLatitude(dto.getLatitude());
        address.setLongitude(dto.getLongitude());
        address.setType(dto.getType());
    }

    private UserProfileResponse mapToResponse(UserProfile user) {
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

    private boolean hasText(String value) {
        return value != null && !value.trim().isEmpty();
    }

    private String normalizeEmail(String emailId) {
        return hasText(emailId) ? emailId.trim().toLowerCase() : null;
    }

    private String normalizePhone(String phoneNo) {
        return hasText(phoneNo) ? phoneNo.trim() : null;
    }
}
