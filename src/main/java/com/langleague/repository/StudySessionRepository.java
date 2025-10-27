package com.langleague.repository;

import com.langleague.domain.StudySession;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the StudySession entity.
 */
@SuppressWarnings("unused")
@Repository
public interface StudySessionRepository extends JpaRepository<StudySession, Long> {}
