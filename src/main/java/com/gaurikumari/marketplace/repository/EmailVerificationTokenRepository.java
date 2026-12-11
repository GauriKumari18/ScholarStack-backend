package com.gaurikumari.marketplace.repository;

import com.gaurikumari.marketplace.model.EmailVerificationToken;
import com.gaurikumari.marketplace.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface EmailVerificationTokenRepository extends JpaRepository<EmailVerificationToken, Long> {

    Optional<EmailVerificationToken> findByTokenHash(String tokenHash);

    // Resend: every older outstanding link stops working
    @Modifying(clearAutomatically = true)
    @Query("update EmailVerificationToken t set t.used = true where t.user = :user and t.used = false")
    int invalidateAllForUser(@Param("user") User user);

    // Atomic "claim": returns 1 for exactly one caller, even if two requests race on the same token
    @Modifying(clearAutomatically = true)
    @Query("update EmailVerificationToken t set t.used = true where t.id = :id and t.used = false")
    int markUsed(@Param("id") Long id);

}