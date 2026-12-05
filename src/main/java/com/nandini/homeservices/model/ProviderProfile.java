package com.nandini.homeservices.model;

import jakarta.persistence.*;

@Entity
@Table(name = "provider_profiles")
public class ProviderProfile {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @OneToOne(optional=false) private User user;
    @ManyToOne(optional=false) private ServiceCategory category;
    private String experience;
    private String description;
    private boolean approved;

    public Long getId(){return id;} public void setId(Long id){this.id=id;}
    public User getUser(){return user;} public void setUser(User user){this.user=user;}
    public ServiceCategory getCategory(){return category;} public void setCategory(ServiceCategory category){this.category=category;}
    public String getExperience(){return experience;} public void setExperience(String experience){this.experience=experience;}
    public String getDescription(){return description;} public void setDescription(String description){this.description=description;}
    public boolean isApproved(){return approved;} public void setApproved(boolean approved){this.approved=approved;}
}
