package com.shopease.model;

import jakarta.persistence.*;

@Entity
@Table(name = "about_info")
public class AboutInfo {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "about_seq")
    @SequenceGenerator(name = "about_seq", sequenceName = "ABOUT_SEQ", allocationSize = 1)
    private Long id;

    @Column(nullable = false)
    private String company;

    @Column(nullable = false)
    private String headOffice;

    @Column(nullable = false)
    private String managingDirector;

    @Column(nullable = false, length = 1000)
    private String mission;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getCompany() { return company; }
    public void setCompany(String company) { this.company = company; }
    public String getHeadOffice() { return headOffice; }
    public void setHeadOffice(String headOffice) { this.headOffice = headOffice; }
    public String getManagingDirector() { return managingDirector; }
    public void setManagingDirector(String managingDirector) { this.managingDirector = managingDirector; }
    public String getMission() { return mission; }
    public void setMission(String mission) { this.mission = mission; }
}

