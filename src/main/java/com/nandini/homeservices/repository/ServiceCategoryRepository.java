package com.nandini.homeservices.repository;
import com.nandini.homeservices.model.ServiceCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface ServiceCategoryRepository extends JpaRepository<ServiceCategory, Long> {
    List<ServiceCategory> findByNameContainingIgnoreCase(String name);
    java.util.Optional<ServiceCategory> findByNameIgnoreCase(String name);
}
