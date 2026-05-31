package com.example.backend.controllers;

import java.util.HashSet;
import java.util.Set;

import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import com.example.backend.models.*;
import com.example.backend.payload.request.DoctorRequest;
import com.example.backend.payload.response.MessageResponse;
import com.example.backend.repository.*;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/admin")
public class AdminController {
    @Autowired
    UserRepository userRepository;
    @Autowired
    DoctorRepository doctorRepository;
    @Autowired
    RoleRepository roleRepository;
    @Autowired
    DiseaseRepository diseaseRepository;
    @Autowired
    PasswordEncoder encoder;

    @PostMapping("/add-doctor")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> addDoctor(@Valid @RequestBody DoctorRequest doctorRequest) {
        if (userRepository.existsByUsername(doctorRequest.getUsername())) {
            return ResponseEntity.badRequest().body(new MessageResponse("Error: Username is already taken!"));
        }
        if (userRepository.existsByEmail(doctorRequest.getEmail())) {
            return ResponseEntity.badRequest().body(new MessageResponse("Error: Email is already in use!"));
        }

        Doctor doctor = new Doctor(
                doctorRequest.getUsername(),
                doctorRequest.getEmail(),
                encoder.encode(doctorRequest.getPassword()),
                doctorRequest.getSpecialization(),
                doctorRequest.getFee(),
                doctorRequest.getAvailableDays());

        Set<Role> roles = new HashSet<>();
        Role doctorRole = roleRepository.findByName(ERole.ROLE_DOCTOR)
                .orElseThrow(() -> new RuntimeException("Error: Role is not found."));
        roles.add(doctorRole);
        doctor.setRoles(roles);

        doctorRepository.save(doctor);
        return ResponseEntity.ok(new MessageResponse("Doctor added successfully!"));
    }

    @PostMapping("/add-disease")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> addDisease(@Valid @RequestBody Disease disease) {
        diseaseRepository.save(disease);
        return ResponseEntity.ok(new MessageResponse("Disease added successfully!"));
    }
}