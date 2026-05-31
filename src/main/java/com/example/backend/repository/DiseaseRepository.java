package com.example.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.example.backend.models.Disease;

@Repository
public interface DiseaseRepository extends JpaRepository<Disease, Long> {
}