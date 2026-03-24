package com.socialmedia.service;

import com.socialmedia.dto.GroupControllerDTO;
import com.socialmedia.entity.Groups;
import java.util.List;

public interface GroupService {
    List<Groups> getAllGroups();
    Groups getGroupById(Integer id);
    Groups createGroup(GroupControllerDTO dto);
    Groups updateGroup(Integer id, GroupControllerDTO dto);
    void deleteGroup(Integer id);
}