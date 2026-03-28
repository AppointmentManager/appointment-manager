package com.aspirants.appointment_manager.repository;

import com.aspirants.appointment_manager.entity.Otp;
import com.aspirants.appointment_manager.enums.OtpChannel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface OtpRepository extends JpaRepository<Otp, Long> {

    /**
     * Find the latest valid (non-verified, non-expired) OTP for a recipient
     */
    Optional<Otp> findFirstByRecipientAndChannelAndIsVerifiedFalseAndExpiresAtAfterOrderByCreatedAtDesc(
            String recipient,
            OtpChannel channel,
            LocalDateTime currentTime);

    /**
     * Find all OTPs created for a recipient within a time window
     */
    @Query("SELECT o FROM Otp o WHERE o.recipient = :recipient " +
            "AND o.channel = :channel " +
            "AND o.createdAt > :since " +
            "ORDER BY o.createdAt DESC")
    List<Otp> findRecentOtps(@Param("recipient") String recipient,
            @Param("channel") OtpChannel channel,
            @Param("since") LocalDateTime since);

    /**
     * Delete all expired OTPs
     */
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("DELETE FROM Otp o WHERE o.expiresAt < :currentTime")
    void deleteExpiredOtps(@Param("currentTime") LocalDateTime currentTime);

    /**
     * Find OTP by recipient and code
     */
    Optional<Otp> findByRecipientAndChannelAndOtpCode(String recipient, OtpChannel channel, String otpCode);
}
