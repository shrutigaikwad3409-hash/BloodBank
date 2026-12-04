package com.bloodbank.bloodbank.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.bloodbank.bloodbank.model.Users;

public interface UserRepository extends JpaRepository<Users, Long> {

    Optional<Users> findByEmail(String email);

    boolean existsByEmail(String email);

    List<Users> findByRole(String role);

    @Query("SELECT u FROM Users u WHERE u.role = :role " +
           "AND (:bloodGroup = '' OR u.bloodGroup = :bloodGroup) " +
           "AND (:city = '' OR LOWER(u.city) LIKE LOWER(CONCAT('%', :city, '%')))")
    List<Users> searchDonors(@Param("role") String role,
                             @Param("bloodGroup") String bloodGroup,
                             @Param("city") String city);
}