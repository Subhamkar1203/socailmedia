package com.socialmedia.controller;

import com.socialmedia.dto.GroupControllerDTO;
import com.socialmedia.entity.Groups;
import com.socialmedia.service.GroupService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/groups")
public class GroupController {

    @Autowired
    private GroupService groupService;

    @GetMapping
    public ResponseEntity<List<Groups>> getAllGroups() {
        return ResponseEntity.ok(groupService.getAllGroups());
    }

    @PostMapping
    public ResponseEntity<Groups> createGroup(@RequestBody GroupControllerDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(groupService.createGroup(dto));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Groups> getGroupById(@PathVariable Integer id) {
        return ResponseEntity.ok(groupService.getGroupById(id));
    }

    @PostMapping("/update/{id}")
    public ResponseEntity<Groups> updateGroup(@PathVariable Integer id,
                                              @RequestBody GroupControllerDTO dto) {
        return ResponseEntity.ok(groupService.updateGroup(id, dto));
    }

    @PostMapping("/delete/{id}")
    public ResponseEntity<?> deleteGroup(@PathVariable Integer id) {
        groupService.deleteGroup(id);
        return ResponseEntity.ok("Group deleted successfully.");
    }
    }