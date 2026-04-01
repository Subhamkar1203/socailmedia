package com.socialmedia.service.impl;

import com.socialmedia.dto.GroupControllerDTO;
import com.socialmedia.dto.GroupResponseDTO;
import com.socialmedia.entity.Groups;
import com.socialmedia.entity.User;
import com.socialmedia.repository.GroupsRepository;
import com.socialmedia.service.GroupService;
import com.socialmedia.exception.GroupNotFoundException;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class GroupServiceImpl implements GroupService {

    private final GroupsRepository groupRepository;

    public GroupServiceImpl(GroupsRepository groupRepository) {
        this.groupRepository = groupRepository;
    }

    @Override
    public GroupResponseDTO createGroup(GroupControllerDTO dto) {

        Integer newId = groupRepository.findAll()
                .stream()
                .map(Groups::getGroupID)
                .max(Integer::compareTo)
                .orElse(1000) + 1;

        User admin = new User();
        admin.setUserID(dto.getAdminID());

        Groups group = new Groups();
        group.setGroupID(newId);
        group.setGroupName(dto.getGroupName());
        group.setAdmin(admin);

        Groups saved = groupRepository.save(group);
        return mapToDTO(saved);
    }

    @Override
    public List<GroupResponseDTO> getAllGroups() {
        return groupRepository.findAll()
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public GroupResponseDTO getGroupById(Integer id) {
        Groups group = groupRepository.findById(id)
                .orElseThrow(() -> new GroupNotFoundException(id));
        return mapToDTO(group);
    }

    @Override
    public GroupResponseDTO updateGroup(Integer id, GroupControllerDTO dto) {

        Groups group = groupRepository.findById(id)
                .orElseThrow(() -> new GroupNotFoundException(id));

        if (dto.getGroupName() != null) {
            group.setGroupName(dto.getGroupName());
        }

        if (dto.getAdminID() != null) {
            User admin = new User();
            admin.setUserID(dto.getAdminID());
            group.setAdmin(admin);
        }

        Groups updated = groupRepository.save(group);
        return mapToDTO(updated);
    }

    @Override
    public List<GroupResponseDTO> getGroupsByAdmin(Integer adminId) {
        return groupRepository.findByAdmin_UserID(adminId)
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public void changeAdmin(Integer groupId, Integer newAdminId) {

        Groups group = groupRepository.findById(groupId)
                .orElseThrow(() -> new GroupNotFoundException(groupId));

        User admin = new User();
        admin.setUserID(newAdminId);

        group.setAdmin(admin);
        groupRepository.save(group);
    }

    @Override
    public List<GroupResponseDTO> searchGroups(String groupName) {
        return groupRepository.findByGroupNameContainingIgnoreCase(groupName)
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<GroupResponseDTO> getGroupsSortedById() {
        return groupRepository.findAllByOrderByGroupIDAsc()
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<GroupResponseDTO> getGroupsSortedByName() {
        return groupRepository.findAllByOrderByGroupNameAsc()
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<GroupResponseDTO> getGroupsSortedByAdmin() {
        return groupRepository.findAllByOrderByAdmin_UserIDAsc()
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    private GroupResponseDTO mapToDTO(Groups group) {
        return new GroupResponseDTO(
                group.getGroupID(),
                group.getGroupName(),
                group.getAdmin() != null ? group.getAdmin().getUserID() : null
        );
    }
}