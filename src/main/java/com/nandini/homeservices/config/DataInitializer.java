package com.nandini.homeservices.config;

import com.nandini.homeservices.model.*;
import com.nandini.homeservices.repository.ServiceCategoryRepository;
import com.nandini.homeservices.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitializer {
    @Bean
    CommandLineRunner initialize(UserRepository users, ServiceCategoryRepository categories, PasswordEncoder encoder,
                                 @Value("${app.admin.password:admin123}") String adminPassword) {
        return args -> {
            String[][] data = {
                {"Plumbing","Pipe repairs, fittings and drain solutions","Wrench","/images/plumbing.jpg"},
                {"Electrical Repairs","Home wiring and electrical repairs","Bolt","/images/electrical.jpg"},
                {"Home Cleaning","Deep cleaning and regular housekeeping","Sparkles","/images/cleaning.jpg"},
                {"Appliance Repair","Repair and maintenance of home appliances","Settings","/images/appliance-repair.jpg"},
                {"Carpentry","Furniture repair and custom woodwork","Hammer","/images/carpentry.jpg"},
                {"Painting","Interior and exterior painting","Paintbrush","/images/painting.jpg"},
                {"Pest Control","Safe residential pest management","Bug","/images/pest-control.jpg"},
                {"Beauty Services","Salon services at your doorstep","Scissors","/images/beauty.jpg"},
                {"AC Servicing","AC installation, repair and cleaning","Fan","/images/ac-service.jpg"},
                {"Home Maintenance","General household maintenance","House","/images/home-maintenance.jpg"},
                {"Gardening","Garden care, pruning and planting","Leaf","/images/gardening.jpg"},
                {"Moving & Packing","Careful packing and moving assistance","Box","/images/moving.jpg"},
                {"Laundry & Ironing","Laundry pickup, washing and ironing","Shirt","/images/laundry.jpg"},
                {"Furniture Assembly","Furniture assembly and installation","Chair","/images/furniture-assembly.jpg"},
                {"Locksmith","Lock repair, replacement and installation","Key","/images/locksmith.jpg"},
                {"Window Cleaning","Streak-free interior and exterior windows","Window","/images/window-cleaning.jpg"},
                {"Flooring Services","Floor installation, repair and polishing","Floor","/images/flooring.jpg"},
                {"Interior Design","Room styling and home interior consultation","Lamp","/images/interior-design.jpg"},
                {"Carpet Cleaning","Deep carpet and upholstery cleaning","Brush","/images/carpet-cleaning.jpg"},
                {"Water Heater Repair","Water heater installation and repair","Droplet","/images/water-heater.jpg"}
            };
            for (String[] row : data) {
                ServiceCategory category = categories.findByNameIgnoreCase(row[0]).orElseGet(ServiceCategory::new);
                category.setName(row[0]); category.setDescription(row[1]); category.setIcon(row[2]);
                category.setImageUrl(row[3]);
                categories.save(category);
            }
            if (users.findByEmail("admin@homeservice.com").isEmpty()) {
                User admin = new User();
                admin.setName("Administrator"); admin.setEmail("admin@homeservice.com");
                admin.setPassword(encoder.encode(adminPassword)); admin.setRole(Role.ADMIN); admin.setEnabled(true);
                users.save(admin);
            }
        };
    }
}
