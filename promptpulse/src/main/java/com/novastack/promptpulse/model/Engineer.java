package com.novastack.promptpulse.model;

import jakarta.persistence.*;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "engineers")
public class Engineer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String fullName;

    @Column(nullable = false)
    private String team;

    @Column(nullable = false)
    private Integer monthlyTokenLimit;

    @Column(nullable = false)
    private boolean active;

    // One engineer can have many usage logs.
    @OneToMany(mappedBy = "engineer")
    private Set<UsageLog> usageLogs = new HashSet<>();

    // An engineer can use multiple AI models.
    @ManyToMany
    @JoinTable(
        name = "engineer_models",
        joinColumns = @JoinColumn(name = "engineer_id"),
        inverseJoinColumns = @JoinColumn(name = "model_id")
    )
    private Set<LlmModel> models = new HashSet<>();

    public Engineer() {
    }

    public Engineer(String fullName, String team,
                    Integer monthlyTokenLimit, boolean active) {
        this.fullName = fullName;
        this.team = team;
        this.monthlyTokenLimit = monthlyTokenLimit;
        this.active = active;
    }

    public Long getId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getTeam() {
        return team;
    }

    public void setTeam(String team) {
        this.team = team;
    }

    public Integer getMonthlyTokenLimit() {
        return monthlyTokenLimit;
    }

    public void setMonthlyTokenLimit(Integer monthlyTokenLimit) {
        this.monthlyTokenLimit = monthlyTokenLimit;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public Set<UsageLog> getUsageLogs() {
        return usageLogs;
    }

    public Set<LlmModel> getModels() {
        return models;
    }
}
