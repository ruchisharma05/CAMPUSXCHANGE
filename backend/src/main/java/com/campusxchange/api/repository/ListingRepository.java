package com.campusxchange.api.repository;

import com.campusxchange.api.model.Listing;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ListingRepository extends JpaRepository<Listing, Long>, JpaSpecificationExecutor<Listing> {
	Page<Listing> findByOwnerUserIdAndStatusNot(Long ownerId, String status, Pageable pageable);
}
