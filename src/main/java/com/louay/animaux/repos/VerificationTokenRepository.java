package com.louay.animaux.repos;

import org.springframework.data.jpa.repository.JpaRepository;
import com.louay.animaux.entities.VerificationToken;

public interface VerificationTokenRepository extends JpaRepository<VerificationToken, Long> {
    VerificationToken findByToken(String token);
}