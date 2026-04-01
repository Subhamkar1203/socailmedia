package com.socialmedia.controller;

import com.socialmedia.dto.GroupControllerDTO;
import com.socialmedia.dto.GroupResponseDTO;
import com.socialmedia.service.GroupService;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/groups")
public class GroupController {

    private final GroupService groupService;

    public GroupController(GroupService groupService) {
        this.groupService = groupService;
    }

    @PostMapping
    public ResponseEntity<GroupResponseDTO> createGroup(@Valid @RequestBody GroupControllerDTO dto) {
        return ResponseEntity.ok(groupService.createGroup(dto));
    }

    @GetMapping
    public ResponseEntity<List<GroupResponseDTO>> getAllGroups() {
        return ResponseEntity.ok(groupService.getAllGroups());
    }

    @GetMapping("/{groupId}")
    public ResponseEntity<GroupResponseDTO> getGroupById(@PathVariable Integer groupId) {
        return ResponseEntity.ok(groupService.getGroupById(groupId));
    }

    @PatchMapping("/{groupId}")
    public ResponseEntity<GroupResponseDTO> updateGroup(@PathVariable Integer groupId,
                                                         @RequestBody GroupControllerDTO dto) {
        return ResponseEntity.ok(groupService.updateGroup(groupId, dto));
    }

    @GetMapping("/admin/{adminId}")
    public ResponseEntity<List<GroupResponseDTO>> getGroupsByAdmin(@PathVariable Integer adminId) {
        return ResponseEntity.ok(groupService.getGroupsByAdmin(adminId));
    }

    @PatchMapping("/{groupId}/admin/{newAdminId}")
    public ResponseEntity<String> changeAdmin(@PathVariable Integer groupId,
                                             @PathVariable Integer newAdminId) {
        groupService.changeAdmin(groupId, newAdminId);
        return ResponseEntity.ok("Admin updated successfully");
    }

    @GetMapping("/search/name/{groupName}")
    public ResponseEntity<List<GroupResponseDTO>> searchGroupsByName(@PathVariable String groupName) {
        return ResponseEntity.ok(groupService.searchGroups(groupName));
    }

    @GetMapping("/sorted/id")
    public ResponseEntity<List<GroupResponseDTO>> getGroupsSortedById() {
        return ResponseEntity.ok(groupService.getGroupsSortedById());
    }

    @GetMapping("/sorted/name")
    public ResponseEntity<List<GroupResponseDTO>> getGroupsSortedByName() {
        return ResponseEntity.ok(groupService.getGroupsSortedByName());
    }

    @GetMapping("/sorted/admin")
    public ResponseEntity<List<GroupResponseDTO>> getGroupsSortedByAdmin() {
        return ResponseEntity.ok(groupService.getGroupsSortedByAdmin());
    }
}