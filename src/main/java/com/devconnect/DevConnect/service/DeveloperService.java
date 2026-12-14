package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.Developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.Developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.dto.Developer.PatchDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.Developer.UpdateDeveloperRequestDTO;

import java.util.List;

public interface DeveloperService {

    List<DeveloperResponseDTO> getAllDevelopers();

    DeveloperResponseDTO getDeveloperByID(Long developerId);

    List<DeveloperResponseDTO> getDevelopersBySkill(String skill);

    DeveloperResponseDTO addDeveloper(CreateDeveloperRequestDTO request);

    DeveloperResponseDTO replaceDeveloper(Long developerId, UpdateDeveloperRequestDTO request);

    DeveloperResponseDTO updateDeveloper(Long developerId, PatchDeveloperRequestDTO request);
}
