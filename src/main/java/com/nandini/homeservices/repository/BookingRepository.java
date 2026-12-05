package com.nandini.homeservices.repository;
import com.nandini.homeservices.model.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface BookingRepository extends JpaRepository<Booking, Long> {
    List<Booking> findByCustomerIdOrderByIdDesc(Long customerId);
    List<Booking> findByProviderIdOrderByIdDesc(Long providerId);
}
