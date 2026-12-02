package com.novastack.promptpulse.mcpserver.model;

import jakarta.persistence.*;

@Entity
@Table(name = "engineers")
public class Engineer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "full_name")
    private String fullName;

    @Column(name = "monthly_token_limit")
    private Long monthlyTokenLimit;

    private Boolean active;

    public Engineer() {
    }

    public Long getId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    }

    public Long getMonthlyTokenLimit() {
        return monthlyTokenLimit;
    }

    public Boolean getActive() {
        return active;
    }
}
