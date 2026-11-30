package com.createbox.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * 首页控制器：当前只负责把根路径引导到项目列表。
 */
@Controller
public class HomeController {

    /**
     * 访问 / 时重定向到 /projects。
     */
    @GetMapping("/")
    public String home() {
        return "redirect:/projects";
    }
}
