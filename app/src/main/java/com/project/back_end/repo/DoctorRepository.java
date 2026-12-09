package com.project.back_end.repo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.project.back_end.models.Doctor;

/** Data access for the doctor table. Spring Data JPA writes the implementation. */
@Repository
public interface DoctorRepository extends JpaRepository<Doctor, Long> {

    /** The doctor with this email, or null if none. */
    Doctor findByEmail(String email);

    /** Doctors whose name contains the text (case-sensitive, partial match). */
    @Query("SELECT d FROM Doctor d WHERE d.name LIKE CONCAT('%', :name, '%')")
    List<Doctor> findByNameLike(@Param("name") String name);

    /** Name contains the text AND specialty matches, both ignoring case. */
    List<Doctor> findByNameContainingIgnoreCaseAndSpecialtyIgnoreCase(String name, String specialty);

    /** Doctors with this specialty, ignoring case. */
    List<Doctor> findBySpecialtyIgnoreCase(String specialty);
}
