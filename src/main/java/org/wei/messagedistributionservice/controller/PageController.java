package org.wei.messagedistributionservice.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.wei.messagedistributionservice.ChannelRepository;
import org.wei.messagedistributionservice.GroupRepository;

@Controller
public class PageController {
    
    private final ChannelRepository channelRepository;
    private final GroupRepository groupRepository;
    
    public PageController(ChannelRepository channelRepository, GroupRepository groupRepository) {
        this.channelRepository = channelRepository;
        this.groupRepository = groupRepository;
    }

    @GetMapping("/")
    public String home() {
        return "public"; // 返回 public.html (位于 templates/)
    }

    @GetMapping("/public")
    public String publicPage() {
        return "public"; // 返回 public.html
    }
    
    @GetMapping("/login")
    public String login() {
        return "login"; // 返回 login.html
    }

    @GetMapping("/home")
    public String securedHome(Model model) {
        long channelCount = channelRepository.count();
        long groupCount = groupRepository.count();
        
        model.addAttribute("channelCount", channelCount);
        model.addAttribute("groupCount", groupCount);
        
        return "home"; // 返回 home.html (需要登录)
    }

    // Spring Security 默认处理 /login 和 /logout。你不需要显式定义它们，
    // 除非你想自定义登录处理逻辑或登录页视图名称。
}