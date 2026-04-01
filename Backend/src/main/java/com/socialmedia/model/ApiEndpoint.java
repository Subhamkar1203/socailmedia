package com.socialmedia.model;

public class ApiEndpoint {

    private String method;
    private String path;
    private String description;
    private String mockJsonResponse;

    public ApiEndpoint(String method, String path, String description, String mockJsonResponse) {
        this.method = method;
        this.path = path;
        this.description = description;
        this.mockJsonResponse = mockJsonResponse;
    }

    public String getMethod() {
        return method;
    }

    public void setMethod(String method) {
        this.method = method;
    }

    public String getPath() {
        return path;
    }

    public void setPath(String path) {
        this.path = path;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getMockJsonResponse() {
        return mockJsonResponse;
    }

    public void setMockJsonResponse(String mockJsonResponse) {
        this.mockJsonResponse = mockJsonResponse;
    }
}
