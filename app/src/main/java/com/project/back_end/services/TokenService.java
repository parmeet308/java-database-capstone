package com.project.back_end.services;

import java.nio.charset.StandardCharsets;
import java.util.Date;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.project.back_end.repo.AdminRepository;
import com.project.back_end.repo.DoctorRepository;
import com.project.back_end.repo.PatientRepository;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

/**
 * Creates and checks JWT tokens.
 * The token's "subject" is the user's identifier: email for doctors and patients,
 * username for admins.
 */
@Component
public class TokenService {

    private static final long SEVEN_DAYS_MS = 7L * 24 * 60 * 60 * 1000;

    private final AdminRepository adminRepository;
    private final DoctorRepository doctorRepository;
    private final PatientRepository patientRepository;

    @Value("${jwt.secret}")
    private String jwtSecret;

    public TokenService(AdminRepository adminRepository,
                        DoctorRepository doctorRepository,
                        PatientRepository patientRepository) {
        this.adminRepository = adminRepository;
        this.doctorRepository = doctorRepository;
        this.patientRepository = patientRepository;
    }

    /** The HMAC-SHA key used to sign and verify tokens (from jwt.secret in application.properties). */
    public SecretKey getSigningKey() {
        return Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
    }

    /** Create a token for this user, valid for 7 days. */
    public String generateToken(String identifier) {
        Date now = new Date();
        return Jwts.builder()
                .subject(identifier)
                .issuedAt(now)
                .expiration(new Date(now.getTime() + SEVEN_DAYS_MS))
                .signWith(getSigningKey())
                .compact();
    }

    /** Read the user identifier (email or username) back out of a token. Throws if invalid or expired. */
    public String extractIdentifier(String token) {
        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload()
                .getSubject();
    }

    /** Same as extractIdentifier (name used by the template's comments). */
    public String extractEmail(String token) {
        return extractIdentifier(token);
    }

    /**
     * True if the token is genuine, not expired, and belongs to an existing user of this role.
     * @param user "admin", "doctor" or "patient"
     */
    public boolean validateToken(String token, String user) {
        try {
            String identifier = extractIdentifier(token);
            switch (user) {
                case "admin":
                    return adminRepository.findByUsername(identifier) != null;
                case "doctor":
                    return doctorRepository.findByEmail(identifier) != null;
                case "patient":
                    return patientRepository.findByEmail(identifier) != null;
                default:
                    return false;
            }
        } catch (Exception e) {
            // bad signature, expired, or malformed token
            return false;
        }
    }
}
