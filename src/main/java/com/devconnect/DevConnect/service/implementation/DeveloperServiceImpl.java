package com.devconnect.DevConnect.service.implementation;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.service.DeveloperService;

@Service
public class DeveloperServiceImpl implements DeveloperService {

    private final DeveloperRepository developerRepository;

    public DeveloperServiceImpl(DeveloperRepository developerRepository) {
        this.developerRepository = developerRepository;
    }

    @Override
    public List<Developer> getAllDevelopers() {

        return developerRepository.findAll();
    }

    @Override
    public Developer getDeveloperByID(Long developerId) {
        return developerRepository.findById(developerId).orElse(null);
    }

    @Override
    public List<Developer> getDevelopersBySkill(String skill) {
        return developerRepository.findDevelopersBySkill(skill);
    }

    @Override
    public Developer addDeveloper(Developer newDeveloper) {
        if (developerRepository.findByEmailOrPhoneNumber(newDeveloper.getEmail(),
                newDeveloper.getPhoneNumber()).isPresent()) {
            return null;
        }

        return developerRepository.save(newDeveloper);
    }

    @Override
    public Developer replaceDeveloper(Long developerId, Developer newDeveloper) {
        if (!developerRepository.existsById(developerId)) {
            return null;
        }

        newDeveloper.setId(developerId);
        return developerRepository.save(newDeveloper);
    }

    @Override
    public Developer updateDeveloper(Long developerId, Map<String, Object> updatedValues) {
        return null;
    }
}
