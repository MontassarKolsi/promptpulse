package com.novastack.promptpulse.model;

import jakarta.persistence.*;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "llm_models")
public class LlmModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String provider;

    @Column(nullable = false)
    private String modelName;

    @Column(nullable = false)
    private boolean active;

    // One model can appear in many usage logs.
    @OneToMany(mappedBy = "model")
    private Set<UsageLog> usageLogs = new HashSet<>();

    // Inverse side of the many-to-many relationship.
    @ManyToMany(mappedBy = "models")
    private Set<Engineer> engineers = new HashSet<>();

    public LlmModel() {
    }

    public LlmModel(String provider, String modelName, boolean active) {
        this.provider = provider;
        this.modelName = modelName;
        this.active = active;
    }

    public Long getId() {
        return id;
    }

    public String getProvider() {
        return provider;
    }

    public void setProvider(String provider) {
        this.provider = provider;
    }

    public String getModelName() {
        return modelName;
    }

    public void setModelName(String modelName) {
        this.modelName = modelName;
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

    public Set<Engineer> getEngineers() {
        return engineers;
    }
}
