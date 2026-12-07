package com.nexjob.job.entity;

import jakarta.persistence.*;
import java.util.UUID;

@Entity
@Table(name = "job_skills")
public class JobSkill {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "job_id", nullable = false)
    private Job job;

    @Column(name = "skill_name", nullable = false, length = 120)
    private String skillName;

    @Column(name = "normalized_skill", nullable = false, length = 120)
    private String normalizedSkill;

    @Column(name = "is_required", nullable = false)
    private boolean required = true;

    public UUID getId() { return id; }
    public Job getJob() { return job; }
    public void setJob(Job job) { this.job = job; }
    public String getSkillName() { return skillName; }
    public void setSkillName(String skillName) { this.skillName = skillName; }
    public String getNormalizedSkill() { return normalizedSkill; }
    public void setNormalizedSkill(String normalizedSkill) { this.normalizedSkill = normalizedSkill; }
    public boolean isRequired() { return required; }
    public void setRequired(boolean required) { this.required = required; }
}
