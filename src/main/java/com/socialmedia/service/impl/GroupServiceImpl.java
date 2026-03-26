package com.socialmedia.service;

import com.socialmedia.dto.GroupControllerDTO;
import com.socialmedia.dto.GroupResponseDTO;
import com.socialmedia.entity.Groups;
import com.socialmedia.repository.GroupRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class GroupServiceImpl implements GroupService {

    private final GroupRepository groupRepository;

    public GroupServiceImpl(GroupRepository groupRepository) {
        this.groupRepository = groupRepository;
    }

    @Override
    public GroupResponseDTO createGroup(GroupControllerDTO dto) {
        Groups group = new Groups();
        group.setGroupName(dto.getGroupName());
        group.setAdminID(dto.getAdminID());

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
                .orElseThrow(() -> new RuntimeException("Group not found"));

        return mapToDTO(group);
    }

    @Override
    public GroupResponseDTO updateGroup(Integer id, GroupControllerDTO dto) {
        Groups group = groupRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Group not found"));

        group.setGroupName(dto.getGroupName());
        group.setAdminID(dto.getAdminID());

        Groups updated = groupRepository.save(group);
        return mapToDTO(updated);
    }

    @Override
    public void deleteGroup(Integer id) {
        if (!groupRepository.existsById(id)) {
            throw new RuntimeException("Group not found");
        }
        groupRepository.deleteById(id);
    }

    private GroupResponseDTO mapToDTO(Groups group) {
        return new GroupResponseDTO(
                group.getGroupID(),
                group.getGroupName(),
                group.getAdminID()
        );
    }
}
