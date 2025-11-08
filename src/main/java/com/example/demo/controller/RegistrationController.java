package com.example.demo.controller;

import com.example.demo.model.Registration;
import com.example.demo.service.RegistrationService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/registrations")
public class RegistrationController {

    private final RegistrationService registrationService;

    public RegistrationController(RegistrationService registrationService) {
        this.registrationService = registrationService;
    }

    @PostMapping("/register")
    public Registration registerStudent(@RequestBody Registration registration) {
        return registrationService.registerStudent(registration);
    }

    @GetMapping("/{id}")
    public Registration getRegistrationById(@PathVariable Integer id) {
        return registrationService.getRegistrationById(id);
    }

    @GetMapping("/all")
    public List<Registration> getAllRegistrations() {
        return registrationService.getAllRegistrations();
    }

    @DeleteMapping("/delete/{id}")
    public void deleteRegistration(@PathVariable Integer id) {
        registrationService.deleteRegistrationById(id);
    }
}
