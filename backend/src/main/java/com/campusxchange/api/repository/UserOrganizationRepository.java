package com.campusxchange.api.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.campusxchange.api.model.UserOrganization;

public interface UserOrganizationRepository extends JpaRepository<UserOrganization, Long> {
}
