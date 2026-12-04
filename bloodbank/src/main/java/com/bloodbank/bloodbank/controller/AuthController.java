package com.bloodbank.bloodbank.controller;
import org.springframework.web.bind.annotation.RequestParam;
import java.security.Principal;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import com.bloodbank.bloodbank.model.Users;
import com.bloodbank.bloodbank.repository.UserRepository;

@Controller
public class AuthController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthController(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping("/")
    public String home() {
        return "index";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }
    @GetMapping("/dashboard")
    public String dashboard(Principal principal,
                            @RequestParam(defaultValue = "") String bloodGroup,
                            @RequestParam(defaultValue = "") String city,
                            Model model) {
        bloodGroup = bloodGroup.trim();
        city = city.trim();

        model.addAttribute("email", principal.getName());
        model.addAttribute("donors", userRepository.searchDonors("ROLE_DONOR", bloodGroup, city));
        model.addAttribute("selectedGroup", bloodGroup);
        model.addAttribute("selectedCity", city);
        return "dashboard";
    }

    @GetMapping("/register")
    public String showRegister(Model model) {
        model.addAttribute("user", new Users());
        return "register";
    }

    @PostMapping("/register")
    public String register(@ModelAttribute("user") Users user, Model model) {
        if (userRepository.existsByEmail(user.getEmail())) {
            model.addAttribute("error", "Email already registered");
            return "register";
        }
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setRole("ROLE_DONOR");
        userRepository.save(user);
        return "redirect:/login?registered";
    }
}
