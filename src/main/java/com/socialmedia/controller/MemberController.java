package com.socialmedia.controller;

import com.socialmedia.model.Member;
import com.socialmedia.service.impl.NotificationServiceImpl;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
public class MemberController {

    private final NotificationServiceImpl.MemberService memberService;

    public MemberController(NotificationServiceImpl.MemberService memberService) {
        this.memberService = memberService;
    }

    @GetMapping("/member/{id}")
    public String memberDetails(@PathVariable int id, Model model) {
        Member member = memberService.getMemberById(id);
        if (member == null) {
            return "redirect:/";
        }

        model.addAttribute("member", member);
        return "member";
    }
}
