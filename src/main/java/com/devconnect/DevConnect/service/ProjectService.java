package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.Project.CreateProjectRequestDTO;
import com.devconnect.DevConnect.dto.Project.PatchProjectRequestDTO;
import com.devconnect.DevConnect.dto.Project.ProjectResponseDTO;
import com.devconnect.DevConnect.dto.Project.UpdateProjectRequestDTO;

import java.util.List;

public interface ProjectService {

    List<ProjectResponseDTO> getAllProjects();

    ProjectResponseDTO getProjectByID(Long projectId);

    List<ProjectResponseDTO> getProjectsByTech(String tech);

    List<ProjectResponseDTO> getProjectsByDeveloperId(Long developerId);

    ProjectResponseDTO addProject(CreateProjectRequestDTO request);

    ProjectResponseDTO replaceProject(Long projectId, UpdateProjectRequestDTO request);

    ProjectResponseDTO updateProject(Long projectId, PatchProjectRequestDTO request);
}
