package com.tutorial.boot_demo.controller;

import com.tutorial.boot_demo.converter.PermissionConverter;
import com.tutorial.boot_demo.dto.PermissionDTO;
import com.tutorial.boot_demo.model.PermissionChangeRequest;
import com.tutorial.boot_demo.model.User;
import com.tutorial.boot_demo.service.PermissionChangeRequestService;
import com.tutorial.boot_demo.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@Controller
public class PermissionController {

    @Autowired
    private PermissionChangeRequestService permissionChangeRequestService;
    @Autowired
    private UserService userService;
    @Autowired
    private PermissionConverter permissionConverter;


    @PostMapping("/requestsLog")
    public ResponseEntity<Page<PermissionChangeRequest>> getRequestsByDateRange(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date startDate,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date endDate) {

        Pageable pageable = PageRequest.of(page - 1, size);
        Page<PermissionChangeRequest> requests = permissionChangeRequestService.findByDateRange(startDate, endDate, pageable);

        return ResponseEntity.ok(requests);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/admin/request-permission-change")
    public ResponseEntity<Map<String, Object>> requestPermissionChange(@RequestBody Map<String, Object> request) {

        // 打印请求体数据
        System.out.println("Request Body: " + request);
        // 获取当前登录的用户
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        String username;
        if (principal instanceof UserDetails) {
            username = ((UserDetails) principal).getUsername();
        } else {
            username = principal.toString();
        }

        // 查找用户对象
        User currentUser = userService.findByUsername(username);
        Integer requestedBy = Math.toIntExact(currentUser.getUserId());

//        // 从请求中提取参数
//        String userIdStr = (String) request.get("userId");
//        String permissionType = (String) request.get("permissionType");
//        String newPermission = (String) request.get("newPermission");
//
//        // 验证 userIdStr 是否为有效的数字字符串
//        if (userIdStr == null || !userIdStr.matches("\\d+")) {
//            throw new IllegalArgumentException("Invalid userId: " + userIdStr);
//        }
//
//        // 将 userIdStr 转换为 Integer
//        Integer userId = Integer.parseInt(userIdStr);
        // 从请求中提取参数
        Integer userId = (Integer) request.get("userId");
        //Integer userId = Integer.valueOf((String) request.get("userId"));
        String permissionType = (String) request.get("permissionType");
        String newPermission = (String) request.get("newPermission");

        User user=userService.findByUserId(Long.valueOf(userId));
        String realNmae=user.getRealName();

        // 调用服务层方法创建权限变更请求
        permissionChangeRequestService.createPermissionChangeRequest(userId,realNmae, newPermission, requestedBy, permissionType);

        // 构建响应
        Map<String, Object> response = new HashMap<>();
        response.put("status", "success");
        return ResponseEntity.ok(response);  // 提交成功后跳转到成功页面
    }

    @PreAuthorize("hasRole('AUDITOR')")
    // 显示审计员请求确认页面
    @GetMapping("/auditor/view-requests")
    public String getRequests(Model model) {
        // 获取当前登录的用户
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        User user = userService.findByUsername(username);
        model.addAttribute("currentUser", user);
        model.addAttribute("requests", permissionConverter.convertPermissionDTO());
        return "forward:/spa.html";  // 返回审计员请求确认页面
    }

    @PreAuthorize("hasRole('AUDITOR')")
    // 显示审计员请求确认页面
    @GetMapping("/auditor/requests")
    @ResponseBody
    public List<PermissionDTO> viewRequests() {
        // 获取请求数据
        List<PermissionDTO> requests = permissionConverter.convertPermissionDTO();

        return requests;
    }

//    @PreAuthorize("hasRole('AUDITOR')")
//    // 审计员确认或拒绝请求
//    @PostMapping("/auditor/confirm-request")
//    public String confirmRequest(@RequestParam Long requestId, @RequestParam String action,Model model) {
//        // 获取当前登录的用户
//        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
//        String username;
//        if (principal instanceof UserDetails) {
//            username = ((UserDetails) principal).getUsername();
//        } else {
//            username = principal.toString();
//        }
//
//        // 查找用户对象
//        User auditor = userService.findByUsername(username);
//        Integer auditorId = Math.toIntExact(auditor.getUserId());
//        permissionChangeRequestService.confirmRequest(requestId, action, auditorId);
//
//        model.addAttribute("currentUser", auditor);
//        model.addAttribute("requests", permissionConverter.convertPermissionDTO());
//        return "forward:/spa.html";  // 确认成功后跳转到成功页面
//    }
@PreAuthorize("hasRole('AUDITOR')")
// 审计员确认或拒绝请求
@PostMapping("/auditor/confirm-request")
@ResponseBody
public Map<String, String> confirmRequest(@RequestBody Map<String, Object> request) {
    // 从请求体中获取参数
    Long requestId = Long.valueOf(request.get("requestId").toString());
    String action = request.get("action").toString();

    // 获取当前登录的用户
    Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    String username;
    if (principal instanceof UserDetails) {
        username = ((UserDetails) principal).getUsername();
    } else {
        username = principal.toString();
    }

    // 查找用户对象
    User auditor = userService.findByUsername(username);
    Integer auditorId = Math.toIntExact(auditor.getUserId());

    // 确认或拒绝请求
    try {
        permissionChangeRequestService.confirmRequest(requestId, action, auditorId);
        return Collections.singletonMap("message", "操作成功");
    } catch (Exception e) {
        return Collections.singletonMap("message", "操作失败: " + e.getMessage());
    }
}
}

