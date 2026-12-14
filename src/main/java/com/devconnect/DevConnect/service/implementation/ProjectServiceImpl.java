package com.devconnect.DevConnect.service.implementation;

import com.devconnect.DevConnect.dto.Project.CreateProjectRequestDTO;
import com.devconnect.DevConnect.dto.Project.PatchProjectRequestDTO;
import com.devconnect.DevConnect.dto.Project.ProjectMemberRequestDTO;
import com.devconnect.DevConnect.dto.Project.ProjectResponseDTO;
import com.devconnect.DevConnect.dto.Project.UpdateProjectRequestDTO;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.MemberRole;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectMember;
import com.devconnect.DevConnect.model.ProjectStatus;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectMemberRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.service.ProjectService;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;
    private final ProjectMemberRepository projectMemberRepository;

    public ProjectServiceImpl(ProjectRepository projectRepository,
            DeveloperRepository developerRepository,
            ProjectMemberRepository projectMemberRepository) {
        this.projectRepository = projectRepository;
        this.developerRepository = developerRepository;
        this.projectMemberRepository = projectMemberRepository;
    }

    @Override
    public List<ProjectResponseDTO> getAllProjects() {
        return projectRepository.findAll().stream()
                .map(ProjectResponseDTO::from)
                .collect(Collectors.toList());
    }

    @Override
    public ProjectResponseDTO getProjectByID(Long projectId) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new EntityNotFoundException("Project not found with id: " + projectId));
        return ProjectResponseDTO.from(project);
    }

    @Override
    public List<ProjectResponseDTO> getProjectsByTech(String tech) {
        if (tech == null || tech.isBlank()) {
            throw new IllegalArgumentException("Search skill/tech query parameter is required");
        }
        return projectRepository.findProjectsBySkill(tech.trim()).stream()
                .map(ProjectResponseDTO::from)
                .collect(Collectors.toList());
    }

    @Override
    public List<ProjectResponseDTO> getProjectsByDeveloperId(Long developerId) {
        if (!developerRepository.existsById(developerId)) {
            throw new EntityNotFoundException("Developer not found with id: " + developerId);
        }
        return projectRepository.findProjectsByDeveloperId(developerId).stream()
                .map(ProjectResponseDTO::from)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public ProjectResponseDTO addProject(CreateProjectRequestDTO request) {
        if (request == null) {
            throw new IllegalArgumentException("Request body must not be null");
        }

        validateRequiredFields(request.getTitle(), request.getDescription(), request.getOwnerId());

        String title = request.getTitle().trim();
        if (projectRepository.existsByTitleIgnoreCase(title)) {
            throw new IllegalStateException("Project with title already exists: " + title);
        }

        Developer owner = developerRepository.findById(request.getOwnerId())
                .orElseThrow(() -> new EntityNotFoundException(
                        "Owner developer not found with id: " + request.getOwnerId()));

        Project project = new Project();
        project.setTitle(title);
        project.setDescription(request.getDescription().trim());
        project.setStatus(request.getStatus() != null ? request.getStatus() : ProjectStatus.OPEN);
        project.setOwner(owner);
        project.setMembers(buildMembers(project, owner, request.getMembers()));

        Project saved = projectRepository.save(project);
        return ProjectResponseDTO.from(saved);
    }

    @Override
    @Transactional
    public ProjectResponseDTO replaceProject(Long projectId, UpdateProjectRequestDTO request) {
        if (request == null) {
            throw new IllegalArgumentException("Request body must not be null");
        }

        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new EntityNotFoundException("Project not found with id: " + projectId));

        validateRequiredFields(request.getTitle(), request.getDescription(), request.getOwnerId());

        String title = request.getTitle().trim();
        if (projectRepository.existsByTitleIgnoreCaseAndProjectIdNot(title, projectId)) {
            throw new IllegalStateException("Project with title already exists: " + title);
        }

        Developer owner = developerRepository.findById(request.getOwnerId())
                .orElseThrow(() -> new EntityNotFoundException(
                        "Owner developer not found with id: " + request.getOwnerId()));

        project.setTitle(title);
        project.setDescription(request.getDescription().trim());
        project.setStatus(request.getStatus() != null ? request.getStatus() : ProjectStatus.OPEN);
        project.setOwner(owner);

        replaceMembers(project, owner, request.getMembers());

        Project saved = projectRepository.saveAndFlush(project);
        return ProjectResponseDTO.from(saved);
    }

    @Override
    @Transactional
    public ProjectResponseDTO updateProject(Long projectId, PatchProjectRequestDTO request) {
        if (request == null) {
            throw new IllegalArgumentException("Request body must not be null");
        }

        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new EntityNotFoundException("Project not found with id: " + projectId));

        if (request.getTitle() != null) {
            if (request.getTitle().isBlank()) {
                throw new IllegalArgumentException("Title must not be blank");
            }
            String title = request.getTitle().trim();
            if (projectRepository.existsByTitleIgnoreCaseAndProjectIdNot(title, projectId)) {
                throw new IllegalStateException("Project with title already exists: " + title);
            }
            project.setTitle(title);
        }

        if (request.getDescription() != null) {
            if (request.getDescription().isBlank()) {
                throw new IllegalArgumentException("Description must not be blank");
            }
            project.setDescription(request.getDescription().trim());
        }

        if (request.getStatus() != null) {
            project.setStatus(request.getStatus());
        }

        Developer owner = project.getOwner();
        boolean ownerChanged = false;
        if (request.getOwnerId() != null) {
            owner = developerRepository.findById(request.getOwnerId())
                    .orElseThrow(() -> new EntityNotFoundException(
                            "Owner developer not found with id: " + request.getOwnerId()));
            if (!owner.getId().equals(project.getOwner().getId())) {
                ownerChanged = true;
            }
            project.setOwner(owner);
        }

        if (request.getMembers() != null) {
            replaceMembers(project, owner, request.getMembers());
        } else if (ownerChanged) {
            ensureOwnerInMembers(project, owner);
        }

        Project saved = projectRepository.saveAndFlush(project);
        return ProjectResponseDTO.from(saved);
    }

    private void validateRequiredFields(String title, String description, Long ownerId) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Project title is required");
        }
        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException("Project description is required");
        }
        if (ownerId == null) {
            throw new IllegalArgumentException("Owner developer ID is required");
        }
    }

    private void replaceMembers(Project project, Developer owner, List<ProjectMemberRequestDTO> memberRequests) {
        List<ProjectMember> existingMembers = new ArrayList<>(project.getMembers());
        project.getMembers().clear();
        if (!existingMembers.isEmpty()) {
            projectMemberRepository.deleteAll(existingMembers);
            projectMemberRepository.flush();
        }
        project.getMembers().addAll(buildMembers(project, owner, memberRequests));
    }

    private void ensureOwnerInMembers(Project project, Developer newOwner) {
        boolean found = false;
        for (ProjectMember member : project.getMembers()) {
            if (member.getDeveloper().getId().equals(newOwner.getId())) {
                member.setMemberRole(MemberRole.OWNER);
                found = true;
            } else if (member.getMemberRole() == MemberRole.OWNER) {
                member.setMemberRole(MemberRole.CONTRIBUTOR);
            }
        }
        if (!found) {
            ProjectMember ownerMembership = new ProjectMember();
            ownerMembership.setProject(project);
            ownerMembership.setDeveloper(newOwner);
            ownerMembership.setMemberRole(MemberRole.OWNER);
            project.getMembers().add(ownerMembership);
        }
    }

    private List<ProjectMember> buildMembers(Project project, Developer owner,
            List<ProjectMemberRequestDTO> memberRequests) {
        Map<Long, ProjectMember> membersByDevId = new LinkedHashMap<>();

        if (memberRequests != null) {
            for (ProjectMemberRequestDTO memberRequest : memberRequests) {
                if (memberRequest == null || memberRequest.getDeveloperId() == null) {
                    throw new IllegalArgumentException("Member developerId is required");
                }
                Long memberDevId = memberRequest.getDeveloperId();
                if (membersByDevId.containsKey(memberDevId)) {
                    throw new IllegalStateException(
                            "Duplicate developer in project members: " + memberDevId);
                }

                Developer dev = memberDevId.equals(owner.getId())
                        ? owner
                        : developerRepository.findById(memberDevId)
                                .orElseThrow(() -> new EntityNotFoundException(
                                        "Member developer not found with id: " + memberDevId));

                ProjectMember member = new ProjectMember();
                member.setProject(project);
                member.setDeveloper(dev);
                MemberRole role = memberRequest.getMemberRole() != null
                        ? memberRequest.getMemberRole()
                        : (dev.getId().equals(owner.getId()) ? MemberRole.OWNER : MemberRole.CONTRIBUTOR);
                member.setMemberRole(role);
                membersByDevId.put(memberDevId, member);
            }
        }

        if (!membersByDevId.containsKey(owner.getId())) {
            ProjectMember ownerMember = new ProjectMember();
            ownerMember.setProject(project);
            ownerMember.setDeveloper(owner);
            ownerMember.setMemberRole(MemberRole.OWNER);
            List<ProjectMember> ordered = new ArrayList<>();
            ordered.add(ownerMember);
            ordered.addAll(membersByDevId.values());
            return ordered;
        }

        return new ArrayList<>(membersByDevId.values());
    }
}
