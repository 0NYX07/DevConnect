package com.devconnect.DevConnect.dto.Developer;

import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.MemberRole;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectMember;
import com.devconnect.DevConnect.model.ProjectStatus;
import com.devconnect.DevConnect.model.Skills;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public class DeveloperResponseDTO {

    private Long developerId;
    private String name;
    private String email;
    private String phoneNumber;
    private String bio;
    private String city;
    private String linkedInURL;
    private String githubInURL;
    private Double yearsOfExperience;
    private List<SkillSummaryDTO> skills;
    private List<ProjectSummaryDTO> ownedProjects;
    private List<EnrolledProjectSummaryDTO> enrolledProjects;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public DeveloperResponseDTO() {
    }

    public static DeveloperResponseDTO from(Developer developer) {
        DeveloperResponseDTO dto = new DeveloperResponseDTO();
        dto.developerId = developer.getId();
        dto.name = developer.getName();
        dto.email = developer.getEmail();
        dto.phoneNumber = developer.getPhoneNumber();
        dto.bio = developer.getBio();
        dto.city = developer.getCity();
        dto.linkedInURL = developer.getLinkedInURL();
        dto.githubInURL = developer.getGithubInURL();
        dto.yearsOfExperience = developer.getYearsOfExperience();

        if (developer.getSkills() != null) {
            dto.skills = developer.getSkills().stream()
                    .map(SkillSummaryDTO::from)
                    .collect(Collectors.toList());
        } else {
            dto.skills = Collections.emptyList();
        }

        if (developer.getOwnedProjects() != null) {
            dto.ownedProjects = developer.getOwnedProjects().stream()
                    .map(ProjectSummaryDTO::from)
                    .collect(Collectors.toList());
        } else {
            dto.ownedProjects = Collections.emptyList();
        }

        if (developer.getEnrolledProjects() != null) {
            dto.enrolledProjects = developer.getEnrolledProjects().stream()
                    .map(EnrolledProjectSummaryDTO::from)
                    .collect(Collectors.toList());
        } else {
            dto.enrolledProjects = Collections.emptyList();
        }

        dto.createdAt = developer.getCreatedAt();
        dto.updatedAt = developer.getUpdatedAt();
        return dto;
    }

    public static class SkillSummaryDTO {
        private Long skillsId;
        private String name;
        private String category;

        public SkillSummaryDTO() {
        }

        public static SkillSummaryDTO from(Skills skill) {
            SkillSummaryDTO dto = new SkillSummaryDTO();
            dto.skillsId = skill.getSkillsId();
            dto.name = skill.getName();
            dto.category = skill.getCategory();
            return dto;
        }

        public Long getSkillsId() {
            return skillsId;
        }

        public String getName() {
            return name;
        }

        public String getCategory() {
            return category;
        }
    }

    public static class ProjectSummaryDTO {
        private Long projectId;
        private String title;
        private ProjectStatus status;

        public ProjectSummaryDTO() {
        }

        public static ProjectSummaryDTO from(Project project) {
            ProjectSummaryDTO dto = new ProjectSummaryDTO();
            dto.projectId = project.getProjectId();
            dto.title = project.getTitle();
            dto.status = project.getStatus();
            return dto;
        }

        public Long getProjectId() {
            return projectId;
        }

        public String getTitle() {
            return title;
        }

        public ProjectStatus getStatus() {
            return status;
        }
    }

    public static class EnrolledProjectSummaryDTO {
        private Long projectId;
        private String title;
        private ProjectStatus status;
        private MemberRole memberRole;
        private LocalDateTime joinedAt;

        public EnrolledProjectSummaryDTO() {
        }

        public static EnrolledProjectSummaryDTO from(ProjectMember member) {
            EnrolledProjectSummaryDTO dto = new EnrolledProjectSummaryDTO();
            if (member.getProject() != null) {
                dto.projectId = member.getProject().getProjectId();
                dto.title = member.getProject().getTitle();
                dto.status = member.getProject().getStatus();
            }
            dto.memberRole = member.getMemberRole();
            dto.joinedAt = member.getJoinedAt();
            return dto;
        }

        public Long getProjectId() {
            return projectId;
        }

        public String getTitle() {
            return title;
        }

        public ProjectStatus getStatus() {
            return status;
        }

        public MemberRole getMemberRole() {
            return memberRole;
        }

        public LocalDateTime getJoinedAt() {
            return joinedAt;
        }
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

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public String getBio() {
        return bio;
    }

    public String getCity() {
        return city;
    }

    public String getLinkedInURL() {
        return linkedInURL;
    }

    public String getGithubInURL() {
        return githubInURL;
    }

    public Double getYearsOfExperience() {
        return yearsOfExperience;
    }

    public List<SkillSummaryDTO> getSkills() {
        return skills;
    }

    public List<ProjectSummaryDTO> getOwnedProjects() {
        return ownedProjects;
    }

    public List<EnrolledProjectSummaryDTO> getEnrolledProjects() {
        return enrolledProjects;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
