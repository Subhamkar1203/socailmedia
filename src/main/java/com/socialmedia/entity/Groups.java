package com.socialmedia.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Id;

@jakarta.persistence.Entity
@jakarta.persistence.Table(name = "`Groups`")
public class Groups {

    @Id
    @Column(name = "groupID")
    private Integer groupID;

    @Column(name = "groupName")
    private String groupName;

    @Column(name = "adminID")
    private Integer adminID;

    public Groups() {}

    public Integer getGroupID() { return groupID; }
    public void setGroupID(Integer groupID) { this.groupID = groupID; }

    public String getGroupName() { return groupName; }
    public void setGroupName(String groupName) { this.groupName = groupName; }

    public Integer getAdminID() { return adminID; }
    public void setAdminID(Integer adminID) { this.adminID = adminID; }
}
