package com.langleague.repository;

import com.langleague.domain.UserAchievement;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the UserAchievement entity.
 */
@SuppressWarnings("unused")
@Repository
public interface UserAchievementRepository extends JpaRepository<UserAchievement, Long> {}
