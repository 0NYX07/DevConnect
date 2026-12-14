package com.devconnect.DevConnect.service.implementation;

import com.devconnect.DevConnect.dto.Developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.Developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.dto.Developer.PatchDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.Developer.UpdateDeveloperRequestDTO;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skills;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.SkillsRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class DeveloperServiceImpl implements DeveloperService {

    private final DeveloperRepository developerRepository;
    private final SkillsRepository skillsRepository;

    public DeveloperServiceImpl(DeveloperRepository developerRepository, SkillsRepository skillsRepository) {
        this.developerRepository = developerRepository;
        this.skillsRepository = skillsRepository;
    }

    @Override
    public List<DeveloperResponseDTO> getAllDevelopers() {
        return developerRepository.findAll().stream()
                .map(DeveloperResponseDTO::from)
                .collect(Collectors.toList());
    }

    @Override
    public DeveloperResponseDTO getDeveloperByID(Long developerId) {
        Developer developer = developerRepository.findById(developerId)
                .orElseThrow(() -> new EntityNotFoundException("Developer not found with id: " + developerId));
        return DeveloperResponseDTO.from(developer);
    }

    @Override
    public List<DeveloperResponseDTO> getDevelopersBySkill(String skill) {
        if (skill == null || skill.isBlank()) {
            return List.of();
        }
        return developerRepository.findDevelopersBySkill(skill.trim()).stream()
                .map(DeveloperResponseDTO::from)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public DeveloperResponseDTO addDeveloper(CreateDeveloperRequestDTO request) {
        if (request == null) {
            throw new IllegalArgumentException("Request body must not be null");
        }

        validateRequiredFields(request.getName(), request.getEmail(), request.getPhoneNumber());

        String name = request.getName().trim();
        String email = request.getEmail().trim();
        String phoneNumber = request.getPhoneNumber().trim();
        String linkedInURL = normalizeOptionalText(request.getLinkedInURL());
        String githubInURL = normalizeOptionalText(request.getGithubInURL());

        checkDuplicatesForCreate(email, phoneNumber, linkedInURL, githubInURL);

        if (request.getYearsOfExperience() != null && request.getYearsOfExperience() < 0) {
            throw new IllegalArgumentException("Years of experience cannot be negative");
        }

        Developer developer = new Developer();
        developer.setName(name);
        developer.setEmail(email);
        developer.setPhoneNumber(phoneNumber);
        developer.setBio(request.getBio() != null ? request.getBio() : "");
        developer.setCity(normalizeOptionalText(request.getCity()));
        developer.setLinkedInURL(linkedInURL);
        developer.setGithubInURL(githubInURL);
        developer.setYearsOfExperience(request.getYearsOfExperience());
        developer.setSkills(resolveSkills(request.getSkillIds(), request.getSkills()));

        Developer saved = developerRepository.save(developer);
        return DeveloperResponseDTO.from(saved);
    }

    @Override
    @Transactional
    public DeveloperResponseDTO replaceDeveloper(Long developerId, UpdateDeveloperRequestDTO request) {
        if (request == null) {
            throw new IllegalArgumentException("Request body must not be null");
        }

        Developer developer = developerRepository.findById(developerId)
                .orElseThrow(() -> new EntityNotFoundException("Developer not found with id: " + developerId));

        validateRequiredFields(request.getName(), request.getEmail(), request.getPhoneNumber());

        String name = request.getName().trim();
        String email = request.getEmail().trim();
        String phoneNumber = request.getPhoneNumber().trim();
        String linkedInURL = normalizeOptionalText(request.getLinkedInURL());
        String githubInURL = normalizeOptionalText(request.getGithubInURL());

        checkDuplicatesForUpdate(developerId, email, phoneNumber, linkedInURL, githubInURL);

        if (request.getYearsOfExperience() != null && request.getYearsOfExperience() < 0) {
            throw new IllegalArgumentException("Years of experience cannot be negative");
        }

        developer.setName(name);
        developer.setEmail(email);
        developer.setPhoneNumber(phoneNumber);
        developer.setBio(request.getBio() != null ? request.getBio() : "");
        developer.setCity(normalizeOptionalText(request.getCity()));
        developer.setLinkedInURL(linkedInURL);
        developer.setGithubInURL(githubInURL);
        developer.setYearsOfExperience(request.getYearsOfExperience());
        developer.setSkills(resolveSkills(request.getSkillIds(), request.getSkills()));

        Developer saved = developerRepository.saveAndFlush(developer);
        return DeveloperResponseDTO.from(saved);
    }

    @Override
    @Transactional
    public DeveloperResponseDTO updateDeveloper(Long developerId, PatchDeveloperRequestDTO request) {
        if (request == null) {
            throw new IllegalArgumentException("Request body must not be null");
        }

        Developer developer = developerRepository.findById(developerId)
                .orElseThrow(() -> new EntityNotFoundException("Developer not found with id: " + developerId));

        if (request.getName() != null) {
            if (request.getName().isBlank()) {
                throw new IllegalArgumentException("Name must not be blank");
            }
            developer.setName(request.getName().trim());
        }

        if (request.getEmail() != null) {
            if (request.getEmail().isBlank()) {
                throw new IllegalArgumentException("Email must not be blank");
            }
            String email = request.getEmail().trim();
            if (developerRepository.existsByEmailIgnoreCaseAndDeveloperIdNot(email, developerId)) {
                throw new IllegalStateException("Developer with email already exists: " + email);
            }
            developer.setEmail(email);
        }

        if (request.getPhoneNumber() != null) {
            if (request.getPhoneNumber().isBlank()) {
                throw new IllegalArgumentException("Phone number must not be blank");
            }
            String phone = request.getPhoneNumber().trim();
            if (developerRepository.existsByPhoneNumberAndDeveloperIdNot(phone, developerId)) {
                throw new IllegalStateException("Developer with phone number already exists: " + phone);
            }
            developer.setPhoneNumber(phone);
        }

        if (request.getBio() != null) {
            developer.setBio(request.getBio());
        }

        if (request.getCity() != null) {
            developer.setCity(normalizeOptionalText(request.getCity()));
        }

        if (request.getLinkedInURL() != null) {
            String linkedInURL = normalizeOptionalText(request.getLinkedInURL());
            if (linkedInURL != null
                    && developerRepository.existsByLinkedInURLAndDeveloperIdNot(linkedInURL, developerId)) {
                throw new IllegalStateException("Developer with LinkedIn URL already exists");
            }
            developer.setLinkedInURL(linkedInURL);
        }

        if (request.getGithubInURL() != null) {
            String githubInURL = normalizeOptionalText(request.getGithubInURL());
            if (githubInURL != null
                    && developerRepository.existsByGithubInURLAndDeveloperIdNot(githubInURL, developerId)) {
                throw new IllegalStateException("Developer with GitHub URL already exists");
            }
            developer.setGithubInURL(githubInURL);
        }

        if (request.getYearsOfExperience() != null) {
            if (request.getYearsOfExperience() < 0) {
                throw new IllegalArgumentException("Years of experience cannot be negative");
            }
            developer.setYearsOfExperience(request.getYearsOfExperience());
        }

        if (request.getSkillIds() != null || request.getSkills() != null) {
            developer.setSkills(resolveSkills(request.getSkillIds(), request.getSkills()));
        }

        Developer saved = developerRepository.saveAndFlush(developer);
        return DeveloperResponseDTO.from(saved);
    }

    private void validateRequiredFields(String name, String email, String phoneNumber) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name is required");
        }
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Email is required");
        }
        if (phoneNumber == null || phoneNumber.isBlank()) {
            throw new IllegalArgumentException("Phone number is required");
        }
    }

    private void checkDuplicatesForCreate(String email, String phoneNumber,
            String linkedInURL, String githubInURL) {
        if (developerRepository.existsByEmailIgnoreCase(email)) {
            throw new IllegalStateException("Developer with email already exists: " + email);
        }
        if (developerRepository.existsByPhoneNumber(phoneNumber)) {
            throw new IllegalStateException("Developer with phone number already exists: " + phoneNumber);
        }
        if (linkedInURL != null && developerRepository.existsByLinkedInURL(linkedInURL)) {
            throw new IllegalStateException("Developer with LinkedIn URL already exists");
        }
        if (githubInURL != null && developerRepository.existsByGithubInURL(githubInURL)) {
            throw new IllegalStateException("Developer with GitHub URL already exists");
        }
    }

    private void checkDuplicatesForUpdate(Long developerId, String email, String phoneNumber,
            String linkedInURL, String githubInURL) {
        if (developerRepository.existsByEmailIgnoreCaseAndDeveloperIdNot(email, developerId)) {
            throw new IllegalStateException("Developer with email already exists: " + email);
        }
        if (developerRepository.existsByPhoneNumberAndDeveloperIdNot(phoneNumber, developerId)) {
            throw new IllegalStateException("Developer with phone number already exists: " + phoneNumber);
        }
        if (linkedInURL != null && developerRepository.existsByLinkedInURLAndDeveloperIdNot(linkedInURL, developerId)) {
            throw new IllegalStateException("Developer with LinkedIn URL already exists");
        }
        if (githubInURL != null && developerRepository.existsByGithubInURLAndDeveloperIdNot(githubInURL, developerId)) {
            throw new IllegalStateException("Developer with GitHub URL already exists");
        }
    }

    private String normalizeOptionalText(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }

    private List<Skills> resolveSkills(List<Long> skillIds, List<String> skillNames) {
        Map<Long, Skills> resolvedById = new LinkedHashMap<>();

        if (skillIds != null && !skillIds.isEmpty()) {
            Set<Long> requestedIds = new LinkedHashSet<>();
            for (Long skillId : skillIds) {
                if (skillId == null) {
                    throw new IllegalArgumentException("Skill ID cannot be null");
                }
                requestedIds.add(skillId);
            }
            List<Skills> foundSkills = skillsRepository.findAllById(requestedIds);
            if (foundSkills.size() != requestedIds.size()) {
                throw new EntityNotFoundException("One or more requested skill IDs do not exist");
            }
            for (Skills found : foundSkills) {
                resolvedById.put(found.getSkillsId(), found);
            }
        }

        if (skillNames != null && !skillNames.isEmpty()) {
            for (String rawName : skillNames) {
                if (rawName == null || rawName.isBlank()) {
                    throw new IllegalArgumentException("Skill name cannot be blank");
                }
                String trimmedName = rawName.trim();
                Skills skill = skillsRepository.findByNameIgnoreCase(trimmedName)
                        .orElseGet(() -> skillsRepository.save(new Skills(trimmedName, "General")));
                resolvedById.put(skill.getSkillsId(), skill);
            }
        }

        return new ArrayList<>(resolvedById.values());
    }
}
