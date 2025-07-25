package org.wei.messagedistributionservice.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PageController {

    @GetMapping("/")
    public String home() {
        return "public"; // 返回 public.html (位于 templates/)
    }

    @GetMapping("/public")
    public String publicPage() {
        return "public"; // 返回 public.html
    }

    @GetMapping("/home")
    public String securedHome() {
        return "home"; // 返回 home.html (需要登录)
    }

    // Spring Security 默认处理 /login 和 /logout。你不需要显式定义它们，
    // 除非你想自定义登录处理逻辑或登录页视图名称。
}
