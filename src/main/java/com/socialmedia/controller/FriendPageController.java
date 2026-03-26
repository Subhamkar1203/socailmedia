package com.socialmedia.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class FriendPageController {

    @GetMapping("/friends-page")
    public String friendsPage() {
        return "Friends/Friends";
    }
}