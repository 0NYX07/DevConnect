package com.devconnect.DevConnect.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

@Entity
@Table(name = "developers")
public class Developer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "developerId")
    private Long developerId;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "email", nullable = false, unique = true)
    private String email;

    @Column(name = "phoneNumber", nullable = false, unique = true)
    private String phoneNumber;

    @Column(name = "bio", nullable = false, length = 1000)
    private String bio;

    @Column(name = "linkedInURL", unique = true)
    private String linkedInURL;

    @Column(name = "githubURL", unique = true)
    private String githubInURL;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(name = "DeveloperSkills", joinColumns = @JoinColumn(name = "developerId"), inverseJoinColumns = @JoinColumn(name = "skillsId"))
    private List<Skills> skills = new ArrayList<>();

    private String city;
    private Double yearsOfExperience;

    @Column(name = "createdAt", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updatedAt")
    private LocalDateTime updatedAt;

    @OneToMany(mappedBy = "owner", cascade = CascadeType.ALL)
    @JsonIgnore
    private List<Project> ownedProjects = new ArrayList<>();

    @OneToMany(mappedBy = "developer", cascade = CascadeType.ALL)
    private List<ProjectMember> enrolledProjects = new ArrayList<>();

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    public Developer() {
    }

    public Developer(Long id, String name, String email) {
        this.developerId = id;
        this.name = name;
        this.email = email;
        this.skills = new ArrayList<>();
        createdAt = LocalDateTime.now();
    }

    public Developer(Long id, String name, String email, String phoneNumber) {
        this.developerId = id;
        this.name = name;
        this.email = email;
        this.skills = new ArrayList<>();
        this.phoneNumber = phoneNumber;
        createdAt = LocalDateTime.now();
    }

    public Long getId() {
        return developerId;
    }

    public void setId(long id2) {
        this.developerId = id2;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return this.email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }

    public List<Skills> getSkills() {
        return skills;
    }

    public void setSkills(List<Skills> skills) {
        if (this.skills == null) {
            this.skills = new ArrayList<>();
        } else {
            this.skills.clear();
        }

        if (skills != null) {
            this.skills.addAll(skills);
        }
    }

    public void addSkill(Skills skill) {
        if (this.skills == null) {
            this.skills = new ArrayList<>();
        }
        if (skill != null) {
            this.skills.add(skill);
        }
    }

    public void addSkills(List<Skills> skills) {
        if (this.skills == null) {
            this.skills = new ArrayList<>();
        }
        if (skills != null) {
            this.skills.addAll(skills);
        }
    }

    public String getLinkedInURL() {
        return linkedInURL;
    }

    public void setLinkedInURL(String linkedInURL) {
        this.linkedInURL = linkedInURL;
    }

    public String getGithubInURL() {
        return githubInURL;
    }

    public void setGithubInURL(String githubInURL) {
        this.githubInURL = githubInURL;
    }

    public Double getYearsOfExperience() {
        return yearsOfExperience;
    }

    public void setYearsOfExperience(Double yearsOfExperience) {
        this.yearsOfExperience = yearsOfExperience;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public List<Project> getOwnedProjects() {
        return ownedProjects;
    }

    public void setOwnedProjects(List<Project> ownedProjects) {
        this.ownedProjects = ownedProjects;
    }

    public List<ProjectMember> getEnrolledProjects() {
        return enrolledProjects;
    }

    public void setEnrolledProjects(List<ProjectMember> enrolledProjects) {
        this.enrolledProjects = enrolledProjects;
    }
}