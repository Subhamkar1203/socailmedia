package com.socialmedia.service;

import com.socialmedia.dto.GroupControllerDTO;
import com.socialmedia.dto.GroupResponseDTO;
import com.socialmedia.entity.Groups;
import com.socialmedia.entity.User;
import com.socialmedia.exception.GroupNotFoundException;
import com.socialmedia.repository.GroupsRepository;
import com.socialmedia.service.impl.GroupServiceImpl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class GroupServiceImplTest {

    @Mock
    private GroupsRepository groupRepository;

    @InjectMocks
    private GroupServiceImpl groupService;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void createGroup_success() {
        GroupControllerDTO dto = new GroupControllerDTO();
        dto.setGroupName("Test Group");
        dto.setAdminID(1);

        Groups existing = new Groups();
        existing.setGroupID(1001);

        Groups saved = new Groups();
        saved.setGroupID(1002);
        saved.setGroupName("Test Group");

        User admin = new User();
        admin.setUserID(1);
        saved.setAdmin(admin);

        when(groupRepository.findAll()).thenReturn(List.of(existing));
        when(groupRepository.save(any(Groups.class))).thenReturn(saved);

        GroupResponseDTO result = groupService.createGroup(dto);

        assertNotNull(result);
        assertEquals("Test Group", result.getGroupName());
        assertEquals(1002, result.getGroupID());
        assertEquals(1, result.getAdminID());
    }

    @Test
    void getAllGroups_success() {
        Groups g1 = new Groups();
        g1.setGroupID(1);
        g1.setGroupName("Group 1");

        User u1 = new User();
        u1.setUserID(1);
        g1.setAdmin(u1);

        Groups g2 = new Groups();
        g2.setGroupID(2);
        g2.setGroupName("Group 2");

        User u2 = new User();
        u2.setUserID(2);
        g2.setAdmin(u2);

        when(groupRepository.findAll()).thenReturn(List.of(g1, g2));

        List<GroupResponseDTO> result = groupService.getAllGroups();

        assertEquals(2, result.size());
    }

    @Test
    void getGroupById_success() {
        Groups group = new Groups();
        group.setGroupID(1);
        group.setGroupName("Test");

        User admin = new User();
        admin.setUserID(1);
        group.setAdmin(admin);

        when(groupRepository.findById(1)).thenReturn(Optional.of(group));

        GroupResponseDTO result = groupService.getGroupById(1);

        assertEquals(1, result.getGroupID());
        assertEquals("Test", result.getGroupName());
    }

    @Test
    void getGroupById_notFound() {
        when(groupRepository.findById(1)).thenReturn(Optional.empty());

        assertThrows(GroupNotFoundException.class, () -> {
            groupService.getGroupById(1);
        });
    }

    @Test
    void updateGroup_success() {
        Groups group = new Groups();
        group.setGroupID(1);
        group.setGroupName("Old");

        User oldAdmin = new User();
        oldAdmin.setUserID(1);
        group.setAdmin(oldAdmin);

        when(groupRepository.findById(1)).thenReturn(Optional.of(group));
        when(groupRepository.save(any(Groups.class))).thenReturn(group);

        GroupControllerDTO dto = new GroupControllerDTO();
        dto.setGroupName("Updated");
        dto.setAdminID(2);

        GroupResponseDTO result = groupService.updateGroup(1, dto);

        assertEquals("Updated", result.getGroupName());
        assertEquals(2, result.getAdminID());
    }

    @Test
    void updateGroup_notFound() {
        when(groupRepository.findById(1)).thenReturn(Optional.empty());

        GroupControllerDTO dto = new GroupControllerDTO();
        dto.setGroupName("Updated");
        dto.setAdminID(2);

        assertThrows(GroupNotFoundException.class, () -> {
            groupService.updateGroup(1, dto);
        });
    }
}