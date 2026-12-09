package com.project.back_end.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.project.back_end.models.Patient;

/** Data access for the patient table. Spring Data JPA writes the implementation. */
@Repository
public interface PatientRepository extends JpaRepository<Patient, Long> {

    /** The patient with this email, or null if none. */
    Patient findByEmail(String email);

    /** A patient matching the email OR the phone number, or null if none. */
    Patient findByEmailOrPhone(String email, String phone);
}
