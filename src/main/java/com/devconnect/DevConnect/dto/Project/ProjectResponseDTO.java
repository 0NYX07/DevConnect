package com.devconnect.DevConnect.dto.Project;

import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.MemberRole;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectMember;
import com.devconnect.DevConnect.model.ProjectStatus;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public class ProjectResponseDTO {

    private Long projectId;
    private String title;
    private String description;
    private ProjectStatus status;
    private DeveloperSummaryDTO owner;
    private List<ProjectMemberSummaryDTO> members;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public ProjectResponseDTO() {
    }

    public static ProjectResponseDTO from(Project project) {
        ProjectResponseDTO dto = new ProjectResponseDTO();
        dto.projectId = project.getProjectId();
        dto.title = project.getTitle();
        dto.description = project.getDescription();
        dto.status = project.getStatus();

        if (project.getOwner() != null) {
            dto.owner = DeveloperSummaryDTO.from(project.getOwner());
        }

        if (project.getMembers() != null) {
            dto.members = project.getMembers().stream()
                    .map(ProjectMemberSummaryDTO::from)
                    .collect(Collectors.toList());
        } else {
            dto.members = Collections.emptyList();
        }

        dto.createdAt = project.getCreatedAt();
        dto.updatedAt = project.getUpdatedAt();
        return dto;
    }

    public static class DeveloperSummaryDTO {
        private Long developerId;
        private String name;
        private String email;

        public DeveloperSummaryDTO() {
        }

        public static DeveloperSummaryDTO from(Developer developer) {
            DeveloperSummaryDTO dto = new DeveloperSummaryDTO();
            dto.developerId = developer.getId();
            dto.name = developer.getName();
            dto.email = developer.getEmail();
            return dto;
        }

        public Long getDeveloperId() {
            return developerId;
        }

        public String getName() {
            return name;
        }

        public String getEmail() {
            return email;
        }
    }

    public static class ProjectMemberSummaryDTO {
        private Long id;
        private Long developerId;
        private String developerName;
        private MemberRole memberRole;
        private LocalDateTime joinedAt;

        public ProjectMemberSummaryDTO() {
        }

        public static ProjectMemberSummaryDTO from(ProjectMember member) {
            ProjectMemberSummaryDTO dto = new ProjectMemberSummaryDTO();
            dto.id = member.getId();
            if (member.getDeveloper() != null) {
                dto.developerId = member.getDeveloper().getId();
                dto.developerName = member.getDeveloper().getName();
            }
            dto.memberRole = member.getMemberRole();
            dto.joinedAt = member.getJoinedAt();
            return dto;
        }

        public Long getId() {
            return id;
        }

        public Long getDeveloperId() {
            return developerId;
        }

        public String getDeveloperName() {
            return developerName;
        }

        public MemberRole getMemberRole() {
            return memberRole;
        }

        public LocalDateTime getJoinedAt() {
            return joinedAt;
        }
    }

    public Long getProjectId() {
        return projectId;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public ProjectStatus getStatus() {
        return status;
    }

    public DeveloperSummaryDTO getOwner() {
        return owner;
    }

    public List<ProjectMemberSummaryDTO> getMembers() {
        return members;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
