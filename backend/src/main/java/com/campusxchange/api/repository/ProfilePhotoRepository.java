package com.campusxchange.api.repository;

import com.campusxchange.api.model.ProfilePhoto;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ProfilePhotoRepository extends JpaRepository<ProfilePhoto, Long> {
    List<ProfilePhoto> findByProfile_ProfileId(Long profileId);
}
