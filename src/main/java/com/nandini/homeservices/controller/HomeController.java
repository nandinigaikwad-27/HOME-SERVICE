package com.nandini.homeservices.controller;

import com.nandini.homeservices.model.*;
import com.nandini.homeservices.repository.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class HomeController {
    private final UserRepository users;
    private final ServiceCategoryRepository categories;
    private final ProviderProfileRepository providers;
    private final BookingRepository bookings;
    private final PasswordEncoder encoder;

    public HomeController(UserRepository users, ServiceCategoryRepository categories,
                          ProviderProfileRepository providers, BookingRepository bookings, PasswordEncoder encoder) {
        this.users=users; this.categories=categories; this.providers=providers; this.bookings=bookings; this.encoder=encoder;
    }

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("categories", categories.findAll());
        return "index";
    }

    @GetMapping("/about")
    public String about() { return "about"; }

    @GetMapping("/services")
    public String services(@RequestParam(required=false) String q, Model model) {
        model.addAttribute("categories", q == null || q.isBlank()
                ? categories.findAll() : categories.findByNameContainingIgnoreCase(q));
        model.addAttribute("q", q);
        return "services";
    }

    @GetMapping("/login")
    public String login() { return "login"; }

    @GetMapping("/register/customer")
    public String customerRegister(Model model) { model.addAttribute("user", new User()); return "register-customer"; }

    @PostMapping("/register/customer")
    public String customerRegister(@ModelAttribute User user) {
        if (users.findByEmail(user.getEmail()).isPresent()) return "redirect:/register/customer?exists";
        user.setPassword(encoder.encode(user.getPassword())); user.setRole(Role.CUSTOMER);
        users.save(user); return "redirect:/login?registered";
    }

    @GetMapping("/register/provider")
    public String providerRegister(Model model) {
        model.addAttribute("user", new User()); model.addAttribute("categories", categories.findAll());
        return "register-provider";
    }

    @PostMapping("/register/provider")
    public String providerRegister(@ModelAttribute User user, @RequestParam Long categoryId,
                                   @RequestParam String experience, @RequestParam String description) {
        if (users.findByEmail(user.getEmail()).isPresent()) return "redirect:/register/provider?exists";
        user.setPassword(encoder.encode(user.getPassword())); user.setRole(Role.PROVIDER); users.save(user);
        ProviderProfile profile = new ProviderProfile();
        profile.setUser(user); profile.setCategory(categories.findById(categoryId).orElseThrow());
        profile.setExperience(experience); profile.setDescription(description); profile.setApproved(false);
        providers.save(profile); return "redirect:/login?registered";
    }

    @GetMapping("/dashboard")
    public String dashboard(Authentication auth) {
        if (auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"))) return "redirect:/admin";
        if (auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_PROVIDER"))) return "redirect:/provider";
        return "redirect:/customer";
    }

    @GetMapping("/customer")
    public String customerDashboard(Authentication auth, Model model) {
        User user = users.findByEmail(auth.getName()).orElseThrow();
        model.addAttribute("user", user); model.addAttribute("bookings", bookings.findByCustomerIdOrderByIdDesc(user.getId()));
        model.addAttribute("categories", categories.findAll());
        return "customer-dashboard";
    }

    @PostMapping("/booking/create")
    public String createBooking(Authentication auth, @RequestParam Long categoryId,
                                @RequestParam java.time.LocalDate appointmentDate,
                                @RequestParam java.time.LocalTime appointmentTime,
                                @RequestParam String address, @RequestParam String problemDescription) {
        User customer = users.findByEmail(auth.getName()).orElseThrow();
        Booking booking = new Booking();
        booking.setCustomer(customer); booking.setCategory(categories.findById(categoryId).orElseThrow());
        booking.setAppointmentDate(appointmentDate); booking.setAppointmentTime(appointmentTime);
        booking.setAddress(address); booking.setProblemDescription(problemDescription);
        bookings.save(booking);
        return "redirect:/customer";
    }

    @GetMapping("/provider")
    public String providerDashboard(Authentication auth, Model model) {
        User user = users.findByEmail(auth.getName()).orElseThrow();
        ProviderProfile profile = providers.findByUserId(user.getId()).orElseThrow();
        model.addAttribute("profile", profile);
        model.addAttribute("bookings", bookings.findByProviderIdOrderByIdDesc(profile.getId()));
        model.addAttribute("statuses", BookingStatus.values());
        return "provider-dashboard";
    }

    @PostMapping("/provider/status")
    public String providerStatus(@RequestParam Long bookingId, @RequestParam BookingStatus status) {
        Booking booking = bookings.findById(bookingId).orElseThrow();
        booking.setStatus(status); bookings.save(booking);
        return "redirect:/provider";
    }

    @PostMapping("/admin/booking/{id}/assign")
    public String assignBooking(@PathVariable Long id, @RequestParam Long providerId) {
        Booking booking = bookings.findById(id).orElseThrow();
        ProviderProfile provider = providers.findById(providerId).orElseThrow();
        if (!provider.isApproved()) return "redirect:/admin";
        booking.setProvider(provider);
        booking.setStatus(BookingStatus.ASSIGNED);
        bookings.save(booking);
        return "redirect:/admin";
    }

    @GetMapping("/admin")
    public String adminDashboard(Model model) {
        model.addAttribute("users", users.findAll());
        model.addAttribute("categories", categories.findAll());
        model.addAttribute("providers", providers.findAll());
        model.addAttribute("bookings", bookings.findAll());
        return "admin-dashboard";
    }

    @PostMapping("/admin/category")
    public String addCategory(@RequestParam String name, @RequestParam String description) {
        ServiceCategory category = new ServiceCategory();
        category.setName(name); category.setDescription(description); categories.save(category);
        return "redirect:/admin";
    }

    @PostMapping("/admin/provider/{id}/approve")
    public String approveProvider(@PathVariable Long id) {
        ProviderProfile provider = providers.findById(id).orElseThrow();
        provider.setApproved(!provider.isApproved()); providers.save(provider);
        return "redirect:/admin";
    }

    @PostMapping("/admin/user/{id}/toggle")
    public String toggleUser(@PathVariable Long id) {
        User user = users.findById(id).orElseThrow();
        user.setEnabled(!user.isEnabled()); users.save(user);
        return "redirect:/admin";
    }
}
