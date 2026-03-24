package com.socialmedia.model;

import java.util.List;

public class Member {

    private int id;
    private String name;
    private String role;
    private String imagePath;
    private List<ApiEndpoint> endpoints;

    public Member(int id, String name, String role, String imagePath, List<ApiEndpoint> endpoints) {
        this.id = id;
        this.name = name;
        this.role = role;
        this.imagePath = imagePath;
        this.endpoints = endpoints;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getImagePath() {
        return imagePath;
    }

    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }

    public List<ApiEndpoint> getEndpoints() {
        return endpoints;
    }

    public void setEndpoints(List<ApiEndpoint> endpoints) {
        this.endpoints = endpoints;
    }
}
