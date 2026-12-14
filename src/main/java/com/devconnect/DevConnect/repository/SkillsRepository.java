package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.Skills;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SkillsRepository extends JpaRepository<Skills, Long> {

    Optional<Skills> findByNameIgnoreCase(String name);

    List<Skills> findByCategoryIgnoreCase(String category);

    boolean existsByNameIgnoreCase(String name);
}
