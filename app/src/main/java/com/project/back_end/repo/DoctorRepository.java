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

    /** Doctors whose name contains the text (partial match, ignores case so "lee" finds "Dr. Sarah Lee"). */
    @Query("SELECT d FROM Doctor d WHERE LOWER(d.name) LIKE LOWER(CONCAT('%', :name, '%'))")
    List<Doctor> findByNameLike(@Param("name") String name);

    /** Name contains the text AND specialty matches, both ignoring case. */
    @Query("SELECT d FROM Doctor d " +
           "WHERE LOWER(d.name) LIKE LOWER(CONCAT('%', :name, '%')) " +
           "AND LOWER(d.specialty) = LOWER(:specialty)")
    List<Doctor> findByNameContainingIgnoreCaseAndSpecialtyIgnoreCase(@Param("name") String name,
                                                                      @Param("specialty") String specialty);

    /** Doctors with this specialty, ignoring case. */
    List<Doctor> findBySpecialtyIgnoreCase(String specialty);
}
