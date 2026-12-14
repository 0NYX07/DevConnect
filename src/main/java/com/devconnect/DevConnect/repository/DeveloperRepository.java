package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.Developer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.HashMap;
import java.util.List;
import java.util.Optional;

/**
 * DeveloperRepository provides all database operations for Developer entities.
 *
 * JpaRepository<Developer, Long> means:
 *   - Developer: the entity type this repository manages
 *   - Long: the type of the entity's @Id field
 *
 * Spring Data JPA auto-generates the implementation at startup.
 * We write ZERO SQL for standard CRUD operations.
 */
@Repository
public interface DeveloperRepository extends JpaRepository<Developer, Long> {

    Optional<Developer> findByEmail(String email);

    List<Developer> findByEmailContaining(String domainName);

    Optional<Developer> findByPhoneNumber(String phoneNumber);

    @Query("SELECT DISTINCT d FROM Developer d JOIN d.skills s" +
            " WHERE LOWER(s.name) = LOWER(:skillName)")
    List<Developer> findDevelopersBySkill(@Param("skillName") String skill);

    Optional<Developer> findByEmailOrPhoneNumber(String email, String phoneNumber);

    @Query(value = "SELECT COUNT(*) FROM developers WHERE " +
            "email = :email OR phone_number = :phoneNumber", nativeQuery = true)
    public boolean existsByEmailOrPhoneNumber(@Param("email") String email, @Param("phoneNumber") String phoneNumber);

}
