package com.tutorial.boot_demo.controller;

import com.tutorial.boot_demo.model.User;
import com.tutorial.boot_demo.model.Whitelist;
import com.tutorial.boot_demo.service.UserService;
import com.tutorial.boot_demo.service.WhitelistService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Controller
@RequestMapping
//@PreAuthorize("principal.whiteListPer == 1")
public class WhitelistController {

    @Autowired
    private WhitelistService whitelistService;
    @Autowired
    private UserService userService;

    // 页面渲染
//    @RequestMapping("/whitelist")
//    public String viewWhitelist(Model model) {
//        model.addAttribute("whitelists", whitelistService.getAllWhitelists());
//        // 获取当前登录的用户
//        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
//        String username = authentication.getName();
//        User user = userService.findByUsername(username);
//        model.addAttribute("currentUser", user);
//        return "whiteList";
//    }

    @PostMapping("/whitelist")
    @ResponseBody
    public ResponseEntity<Page<Whitelist>> viewWhitelist(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page-1, size);
        Page<Whitelist> whitelists = whitelistService.getAllWhitelists(pageable);

        return ResponseEntity.ok(whitelists);
    }

//    @GetMapping("/list")
//    @ResponseBody
//    public List<Whitelist> getWhitelist() {
//
//        return whitelistService.getAllWhitelists();
//    }
    // 添加新的白名单项
    @PostMapping("/addWhiteList")
    @ResponseBody
    public String addWhitelist(@RequestBody Map<String, String> request) {
        String content = request.get("content");
        Whitelist whiteList = new Whitelist(content);
        whitelistService.addWhitelist(whiteList);
        return "forward:/spa.html";
    }

    // 更新白名单项
    @PostMapping("/update/{id}")
    public String updateWhitelist(@PathVariable Integer id, @RequestParam String content) {
        Whitelist whiteList = new Whitelist(content);
        whitelistService.updateWhitelist(id, whiteList);
        return "redirect:/whitelist";
    }

    // 删除白名单项
    @DeleteMapping("/deleteWhiteList")
    @ResponseBody
    public String deleteWhiteList(@RequestBody Map<String, Integer> request) {
        Integer id = request.get("id");
        whitelistService.deleteWhitelist(id);
        return "forward:/spa.html";
    }
}

