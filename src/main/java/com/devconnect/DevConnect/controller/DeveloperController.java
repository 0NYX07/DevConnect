package com.devconnect.DevConnect.controller;

import com.devconnect.DevConnect.dto.Developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.Developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.dto.Developer.PatchDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.Developer.UpdateDeveloperRequestDTO;
import com.devconnect.DevConnect.service.DeveloperService;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.function.Supplier;

@RestController
@RequestMapping("/api/v1/developer")
public class DeveloperController {

    private final DeveloperService developerService;

    public DeveloperController(DeveloperService developerService) {
        this.developerService = developerService;
    }

    @GetMapping({ "", "/" })
    public ResponseEntity<List<DeveloperResponseDTO>> getDevelopers() {
        return ResponseEntity.ok(developerService.getAllDevelopers());
    }

    @GetMapping("/{id}")
    public ResponseEntity<DeveloperResponseDTO> getDeveloperByID(@PathVariable Long id) {
        try {
            DeveloperResponseDTO developer = developerService.getDeveloperByID(id);
            return ResponseEntity.ok(developer);
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }

    @GetMapping("/search")
    public ResponseEntity<List<DeveloperResponseDTO>> getDevelopersBySkill(@RequestParam String skill) {
        return ResponseEntity.ok(developerService.getDevelopersBySkill(skill));
    }

    @PostMapping({ "", "/" })
    public ResponseEntity<DeveloperResponseDTO> createDeveloper(
            @RequestBody CreateDeveloperRequestDTO request) {
        return handleRequest(() -> {
            DeveloperResponseDTO newDev = developerService.addDeveloper(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(newDev);
        });
    }

    @PutMapping("/{id}")
    public ResponseEntity<DeveloperResponseDTO> replaceDeveloper(
            @PathVariable Long id,
            @RequestBody UpdateDeveloperRequestDTO request) {
        return handleRequest(() -> ResponseEntity.ok(developerService.replaceDeveloper(id, request)));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<DeveloperResponseDTO> updateDeveloper(
            @PathVariable Long id,
            @RequestBody PatchDeveloperRequestDTO request) {
        return handleRequest(() -> ResponseEntity.ok(developerService.updateDeveloper(id, request)));
    }

    private ResponseEntity<DeveloperResponseDTO> handleRequest(
            Supplier<ResponseEntity<DeveloperResponseDTO>> action) {
        try {
            return action.get();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
    }
}
