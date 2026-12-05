package com.nandini.homeservices.repository;
import com.nandini.homeservices.model.ProviderProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
public interface ProviderProfileRepository extends JpaRepository<ProviderProfile, Long> {
    Optional<ProviderProfile> findByUserId(Long userId);
}
