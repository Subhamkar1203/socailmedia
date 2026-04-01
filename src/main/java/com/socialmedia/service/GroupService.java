package com.socialmedia.service;

import com.socialmedia.dto.GroupControllerDTO;
import com.socialmedia.dto.GroupResponseDTO;

import java.util.List;

public interface GroupService {

    GroupResponseDTO createGroup(GroupControllerDTO dto);

    List<GroupResponseDTO> getAllGroups();

    GroupResponseDTO getGroupById(Integer id);

    GroupResponseDTO updateGroup(Integer id, GroupControllerDTO dto);

    List<GroupResponseDTO> getGroupsByAdmin(Integer adminId);

    void changeAdmin(Integer groupId, Integer newAdminId);

    List<GroupResponseDTO> searchGroups(String groupName);

    List<GroupResponseDTO> getGroupsSortedById();

    List<GroupResponseDTO> getGroupsSortedByName();

    List<GroupResponseDTO> getGroupsSortedByAdmin();
}