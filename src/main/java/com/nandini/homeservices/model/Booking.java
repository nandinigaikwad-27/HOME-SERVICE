package com.nandini.homeservices.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Table(name = "bookings")
public class Booking {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional=false) private User customer;
    @ManyToOne private ProviderProfile provider;
    @ManyToOne(optional=false) private ServiceCategory category;
    @Column(nullable=false) private LocalDate appointmentDate;
    @Column(nullable=false) private LocalTime appointmentTime;
    @Column(length=1000) private String address;
    @Column(length=1000) private String problemDescription;
    @Enumerated(EnumType.STRING) @Column(nullable=false)
    private BookingStatus status = BookingStatus.PENDING;

    public Long getId(){return id;} public void setId(Long id){this.id=id;}
    public User getCustomer(){return customer;} public void setCustomer(User customer){this.customer=customer;}
    public ProviderProfile getProvider(){return provider;} public void setProvider(ProviderProfile provider){this.provider=provider;}
    public ServiceCategory getCategory(){return category;} public void setCategory(ServiceCategory category){this.category=category;}
    public LocalDate getAppointmentDate(){return appointmentDate;} public void setAppointmentDate(LocalDate appointmentDate){this.appointmentDate=appointmentDate;}
    public LocalTime getAppointmentTime(){return appointmentTime;} public void setAppointmentTime(LocalTime appointmentTime){this.appointmentTime=appointmentTime;}
    public String getAddress(){return address;} public void setAddress(String address){this.address=address;}
    public String getProblemDescription(){return problemDescription;} public void setProblemDescription(String problemDescription){this.problemDescription=problemDescription;}
    public BookingStatus getStatus(){return status;} public void setStatus(BookingStatus status){this.status=status;}
}
