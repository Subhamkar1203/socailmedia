package com.socialmedia.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.socialmedia.dto.GroupControllerDTO;
import com.socialmedia.dto.GroupResponseDTO;
import com.socialmedia.service.GroupService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(GroupController.class)
class GroupControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private GroupService groupService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void createGroup_success() throws Exception {
        GroupControllerDTO request = new GroupControllerDTO();
        request.setGroupName("Test Group");
        request.setAdminID(1);

        GroupResponseDTO response = new GroupResponseDTO(1, "Test Group", 1);

        when(groupService.createGroup(any(GroupControllerDTO.class)))
                .thenReturn(response);

        mockMvc.perform(post("/api/groups")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.groupName").value("Test Group"))
                .andExpect(jsonPath("$.groupID").value(1));
    }

    @Test
    void getAllGroups_success() throws Exception {
        GroupResponseDTO g1 = new GroupResponseDTO(1, "Group 1", 1);
        GroupResponseDTO g2 = new GroupResponseDTO(2, "Group 2", 2);

        when(groupService.getAllGroups()).thenReturn(List.of(g1, g2));

        mockMvc.perform(get("/api/groups"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size()").value(2));
    }

    @Test
    void getGroupById_success() throws Exception {
        GroupResponseDTO response = new GroupResponseDTO(1, "Test Group", 1);

        when(groupService.getGroupById(1)).thenReturn(response);

        mockMvc.perform(get("/api/groups/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.groupID").value(1))
                .andExpect(jsonPath("$.groupName").value("Test Group"));
    }

    @Test
    void getGroup_notFound() throws Exception {
        when(groupService.getGroupById(999))
                .thenThrow(new RuntimeException("Group not found"));

        mockMvc.perform(get("/api/groups/999"))
                .andExpect(status().isInternalServerError());
    }

    @Test
    void updateGroup_success() throws Exception {
        GroupControllerDTO request = new GroupControllerDTO();
        request.setGroupName("Updated Group");
        request.setAdminID(1);

        GroupResponseDTO response = new GroupResponseDTO(1, "Updated Group", 1);

        when(groupService.updateGroup(eq(1), any(GroupControllerDTO.class)))
                .thenReturn(response);

        mockMvc.perform(put("/api/groups/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.groupName").value("Updated Group"));
    }

    @Test
    void updateGroup_notFound() throws Exception {
        GroupControllerDTO request = new GroupControllerDTO();
        request.setGroupName("Test");
        request.setAdminID(1);

        when(groupService.updateGroup(eq(999), any()))
                .thenThrow(new RuntimeException("Group not found"));

        mockMvc.perform(put("/api/groups/999")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isInternalServerError());
    }
}