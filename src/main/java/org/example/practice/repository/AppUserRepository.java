package org.example.practice.repository;

import org.example.practice.Entity.AppUser;
import org.example.practice.Entity.Role;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AppUserRepository extends JpaRepository<AppUser, Long> {

    Optional<AppUser> findByEmail(String email);

    boolean existsByEmail(String email);

    boolean existsByEmailIgnoreCase(String email);

    Optional<AppUser> findByEmailIgnoreCase(String email);

    Optional<AppUser> findByStudent_Id(Long studentId);

    Optional<AppUser> findByTeacher_Id(Integer teacherId);

    boolean existsByStudent_Id(Long studentId);

    boolean existsByTeacher_Id(Integer teacherId);

    boolean existsByRole(Role role);

}
