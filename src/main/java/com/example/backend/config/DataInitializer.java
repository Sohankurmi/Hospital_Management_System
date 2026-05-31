package com.example.backend.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.example.backend.models.ERole;
import com.example.backend.models.Role;
import com.example.backend.repository.RoleRepository;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    RoleRepository roleRepository;

    @Override
    public void run(String... args) throws Exception {
        if (roleRepository.findByName(ERole.ROLE_ADMIN).isEmpty()) {
            roleRepository.save(new Role(ERole.ROLE_ADMIN));
        }
        if (roleRepository.findByName(ERole.ROLE_DOCTOR).isEmpty()) {
            roleRepository.save(new Role(ERole.ROLE_DOCTOR));
        }
        if (roleRepository.findByName(ERole.ROLE_PATIENT).isEmpty()) {
            roleRepository.save(new Role(ERole.ROLE_PATIENT));
        }
    }
}