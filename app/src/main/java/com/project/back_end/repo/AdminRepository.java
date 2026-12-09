package com.project.back_end.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.project.back_end.models.Admin;

/** Data access for the admin table. Spring Data JPA writes the implementation. */
@Repository
public interface AdminRepository extends JpaRepository<Admin, Long> {

    /** The admin with this username, or null if none. */
    Admin findByUsername(String username);
}
