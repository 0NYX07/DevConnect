package com.devconnect.DevConnect.controller;

import com.devconnect.DevConnect.dto.Project.CreateProjectRequestDTO;
import com.devconnect.DevConnect.dto.Project.PatchProjectRequestDTO;
import com.devconnect.DevConnect.dto.Project.ProjectResponseDTO;
import com.devconnect.DevConnect.dto.Project.UpdateProjectRequestDTO;
import com.devconnect.DevConnect.service.ProjectService;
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
@RequestMapping("/api/v1/project")
public class ProjectController {

    private final ProjectService projectService;

    public ProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }

    @GetMapping({ "", "/" })
    public ResponseEntity<List<ProjectResponseDTO>> getProjects() {
        return ResponseEntity.ok(projectService.getAllProjects());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProjectResponseDTO> getProjectByID(@PathVariable Long id) {
        try {
            ProjectResponseDTO project = projectService.getProjectByID(id);
            return ResponseEntity.ok(project);
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }

    @GetMapping("/search")
    public ResponseEntity<List<ProjectResponseDTO>> getProjectsByTech(
            @RequestParam(required = false) String tech,
            @RequestParam(required = false) String skill) {
        String searchSkill = (skill != null && !skill.isBlank()) ? skill : tech;
        try {
            return ResponseEntity.ok(projectService.getProjectsByTech(searchSkill));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }

    @GetMapping("/developer/{developerId}")
    public ResponseEntity<List<ProjectResponseDTO>> getProjectsByDeveloperId(@PathVariable Long developerId) {
        try {
            return ResponseEntity.ok(projectService.getProjectsByDeveloperId(developerId));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }

    @PostMapping({ "", "/" })
    public ResponseEntity<ProjectResponseDTO> createProject(
            @RequestBody CreateProjectRequestDTO request) {
        return handleRequest(() -> {
            ProjectResponseDTO newProject = projectService.addProject(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(newProject);
        });
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProjectResponseDTO> replaceProject(
            @PathVariable Long id,
            @RequestBody UpdateProjectRequestDTO request) {
        return handleRequest(() -> ResponseEntity.ok(projectService.replaceProject(id, request)));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<ProjectResponseDTO> updateProject(
            @PathVariable Long id,
            @RequestBody PatchProjectRequestDTO request) {
        return handleRequest(() -> ResponseEntity.ok(projectService.updateProject(id, request)));
    }

    private ResponseEntity<ProjectResponseDTO> handleRequest(
            Supplier<ResponseEntity<ProjectResponseDTO>> action) {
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
