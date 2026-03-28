package com.socialmedia.controller;

import com.socialmedia.model.ApiEndpoint;
import com.socialmedia.model.Member;
import com.socialmedia.service.impl.NotificationServiceImpl;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
public class EndpointController {

    private final NotificationServiceImpl.MemberService memberService;

    public EndpointController(NotificationServiceImpl.MemberService memberService) {
        this.memberService = memberService;
    }

    @GetMapping("/endpoint/{memberId}/{endpointIndex}")
    public String endpointDetails(@PathVariable int memberId, @PathVariable int endpointIndex, Model model) {
        Member member = memberService.getMemberById(memberId);
        if (member == null || endpointIndex < 0 || endpointIndex >= member.getEndpoints().size()) {
            return "redirect:/";
        }

        ApiEndpoint endpoint = member.getEndpoints().get(endpointIndex);
        model.addAttribute("member", member);
        model.addAttribute("endpoint", endpoint);
        model.addAttribute("endpointIndex", endpointIndex);
        return "endpoint";
    }
}
