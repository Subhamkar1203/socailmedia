package com.socialmedia.service.impl;

import com.socialmedia.dto.GroupControllerDTO;
import com.socialmedia.entity.Groups;
import com.socialmedia.repository.GroupsRepository;
import com.socialmedia.service.GroupService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class GroupServiceImpl implements GroupService {

    @Autowired
    private GroupsRepository groupsRepository;

    @Override
    public List<Groups> getAllGroups() {
        return groupsRepository.findAll();
    }

    @Override
    public Groups getGroupById(Integer id) {
        return groupsRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Group not found with id: " + id));
    }

    @Override
    public Groups createGroup(GroupControllerDTO dto) {
        Groups group = new Groups();
        group.setGroupName(dto.getGroupName());
        group.setAdminID(dto.getAdminID());
        return groupsRepository.save(group);
    }

    @Override
    public Groups updateGroup(Integer id, GroupControllerDTO dto) {
        Groups group = getGroupById(id);
        group.setGroupName(dto.getGroupName());
        group.setAdminID(dto.getAdminID());
        return groupsRepository.save(group);
    }

    @Override
    public void deleteGroup(Integer id) {
        if (!groupsRepository.existsById(id))
            throw new RuntimeException("Group not found with id: " + id);
        groupsRepository.deleteById(id);
    }
}