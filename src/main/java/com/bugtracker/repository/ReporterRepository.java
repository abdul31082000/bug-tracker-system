package com.bugtracker.repository;

import com.bugtracker.model.Reporter;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface ReporterRepository extends JpaRepository<Reporter, Long> {
    Optional<Reporter> findByEmail(String email);
    boolean existsByEmail(String email);
}
