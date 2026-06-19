package com.campusxchange.api.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.campusxchange.api.model.Skill;

public interface SkillRepository extends JpaRepository<Skill, Long> {
}
