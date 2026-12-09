package com.project.back_end.repo;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.project.back_end.models.Prescription;

/** Data access for the MongoDB "prescriptions" collection. */
@Repository
public interface PrescriptionRepository extends MongoRepository<Prescription, String> {

    /** Prescriptions written for one appointment. */
    List<Prescription> findByAppointmentId(Long appointmentId);
}
