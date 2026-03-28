package com.socialmedia.controller;

import com.socialmedia.service.impl.NotificationServiceImpl;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    private final NotificationServiceImpl.MemberService memberService;

    public HomeController(NotificationServiceImpl.MemberService memberService) {
        this.memberService = memberService;
    }

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("members", memberService.getAllMembers());
        return "index";
    }
}
