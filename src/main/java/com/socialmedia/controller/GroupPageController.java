package com.socialmedia.controller;

import com.socialmedia.entity.Groups;
import com.socialmedia.service.GroupService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.stream.Collectors;

@Controller
public class GroupPageController {

    private final GroupService groupService;

    public GroupPageController(GroupService groupService) {
        this.groupService = groupService;
    }

    @GetMapping("/groups")
    public String groupsPage(@RequestParam(required = false) Integer groupId, Model model) {
        List<Groups> groups = groupService.getAllGroups();
        Groups selectedGroup = null;

        if (groupId != null) {
            selectedGroup = groups.stream()
                    .filter(group -> groupId.equals(group.getGroupID()))
                    .findFirst()
                    .orElse(null);

            if (selectedGroup == null) {
                model.addAttribute("initialStatus", "Group ID " + groupId + " was not found.");
                model.addAttribute("initialStatusType", "error");
            }
        } else if (!groups.isEmpty()) {
            selectedGroup = groups.get(0);
        }

        populateGroupModel(model, groups, selectedGroup);
        return "groups";
    }

    @GetMapping("/all-groups")
    public String allGroupsPage(Model model) {
        List<Groups> groups = groupService.getAllGroups();
        populateGroupModel(model, groups, null);
        return "all-groups";
    }

    @GetMapping("/groups/page")
    public String legacyGroupsPage() {
        return "redirect:/groups";
    }

    @GetMapping("/groups/page/{id}")
    public String legacyGroupDetailsPage(@PathVariable Integer id) {
        return "redirect:/groups?groupId=" + id;
    }

    private void populateGroupModel(Model model, List<Groups> groups, Groups selectedGroup) {
        model.addAttribute("groups", groups);
        model.addAttribute("selectedGroup", selectedGroup);
        model.addAttribute("groupCount", groups.size());
        model.addAttribute("adminCount", groups.stream()
                .map(Groups::getAdminID)
                .filter(adminId -> adminId != null)
                .collect(Collectors.toSet())
                .size());
        model.addAttribute("groupsWithAdmin", groups.stream()
                .filter(group -> group.getAdminID() != null)
                .count());
    }
}
