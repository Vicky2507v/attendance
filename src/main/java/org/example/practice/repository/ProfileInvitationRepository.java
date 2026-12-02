package org.example.practice.repository;

import org.example.practice.Entity.ProfileInvitation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ProfileInvitationRepository extends JpaRepository<ProfileInvitation, Long> {

    Optional<ProfileInvitation> findByInvitationCode(String invitationCode);

    List<ProfileInvitation> findByStudent_IdAndUsedFalse(Long studentId);

    List<ProfileInvitation> findByTeacher_IdAndUsedFalse(Integer teacherId);
}
