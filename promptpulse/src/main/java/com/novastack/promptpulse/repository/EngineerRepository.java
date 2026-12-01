package com.novastack.promptpulse.repository;

import com.novastack.promptpulse.model.Engineer;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EngineerRepository extends JpaRepository<Engineer, Long> {
}
