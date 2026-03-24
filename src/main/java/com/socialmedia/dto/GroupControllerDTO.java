package com.socialmedia.dto;

public class GroupControllerDTO {

    private String groupName;
    private Integer adminID;

    public GroupControllerDTO() {}

    public String getGroupName() { return groupName; }
    public void setGroupName(String groupName) { this.groupName = groupName; }

    public Integer getAdminID() { return adminID; }
    public void setAdminID(Integer adminID) { this.adminID = adminID; }
}