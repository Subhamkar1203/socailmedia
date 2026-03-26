package com.socialmedia.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class MessagePageController {

    @GetMapping("/messages-page")
    public String messagesPage() {
        return "Messages/Messages";
    }
}