package com.tutorial.boot_demo.controller;

import com.tutorial.boot_demo.config.JwtUtils;
import com.tutorial.boot_demo.dto.UserDTO;
import com.tutorial.boot_demo.model.PasswordResetRequest;
import com.tutorial.boot_demo.model.User;
import com.tutorial.boot_demo.service.PermissionChangeRequestService;
import com.tutorial.boot_demo.service.UserService;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import jakarta.validation.Valid;
//import javax.validation.Valid;
import java.security.Principal;
import java.time.Duration;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
public class UserController {
    private static final Logger logger = LoggerFactory.getLogger(UserController.class);

    @Autowired
    private final UserService userService;
    @Autowired
    private JwtUtils jwtUtils;
    @Autowired
    PermissionChangeRequestService permissionChangeRequestService = new PermissionChangeRequestService();
    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public UserController(UserService userService) {
        this.userService = userService;
    }

    //日志管理
    @GetMapping("/logManage")
    public String logManage(Model model) {
        List<UserDTO> users=userService.getUsersAll();
        model.addAttribute("users", users);
        // 获取当前登录的用户
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        User user = userService.findByUsername(username);
        model.addAttribute("currentUser", user);
        return "forward:/spa.html";
    }

    @PostMapping("/refresh-token")
    public ResponseEntity<?> refreshToken(HttpServletRequest request) {
        String oldToken = request.getHeader("Authorization").replace("Bearer ", "");
        Claims claims = jwtUtils.parseToken(oldToken);

        // 检查 Token 是否在有效期内（如剩余时间 < 1 天则允许刷新）
        if (claims.getExpiration().getTime() - System.currentTimeMillis() < 86400000) {
            String newToken = jwtUtils.generateToken(claims.getSubject());
            return ResponseEntity.ok(Map.of("token", newToken));
        }
        return ResponseEntity.status(403).body("Token未到续期时间");
    }



    @GetMapping("/register")
    public String showRegistrationForm(Model model) {
        model.addAttribute("user", new User());
        return "forward:/spa.html";
    }

//    @GetMapping("/login")
//    public String showLoginForm() {
//        return "login";
//    }



//    @PostMapping("/register")
//    public String registerUser(@Valid User user, String confirmPassword, BindingResult result,
//                               RedirectAttributes redirectAttributes) {
//        if (result.hasErrors()) {
//            return "forward:/spa.html"; // 返回注册页面并显示验证错误
//        }
//
//        // 验证用户名是否已经存在
//        if (userService.isUsernameTaken(user.getUserName())) {
//            result.rejectValue("userName", "error.user", "用户名已存在");
//            return "forward:/spa.html";
//        }
//
//        try {
//            permissionChangeRequestService.createUserRequest(user);
////            userService.saveUser(user);
//            // 注册成功，设置成功消息
//            redirectAttributes.addFlashAttribute("successMessage", "注册信息已提交审计员！3秒后返回登录页面...");
//            return "redirect:/register"; // 保持重定向到注册页面
//        } catch (IllegalArgumentException e) {
//            redirectAttributes.addFlashAttribute("error", e.getMessage());
//            return "redirect:/register"; // 重定向回注册页面并显示错误信息
//        }
//    }

    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@Valid @RequestBody User user, BindingResult result) {
        if (result.hasErrors()) {
            // 返回验证错误信息
            Map<String, String> errors = new HashMap<>();
            result.getFieldErrors().forEach(error -> errors.put(error.getField(), error.getDefaultMessage()));
            return ResponseEntity.ok().body(errors);
        }

        // 验证用户名是否已经存在
        if (userService.isUsernameTaken(user.getUserName())) {
            return ResponseEntity.ok().body(Collections.singletonMap("message", "用户名已存在"));
        }

        try {
            permissionChangeRequestService.createUserRequest(user);
            // 注册成功，返回成功消息
            return ResponseEntity.ok(Collections.singletonMap("successMessage", "注册信息已提交审计员！3秒后返回登录页面..."));
        } catch (IllegalArgumentException e) {
            // 返回错误信息
            return ResponseEntity.ok().body(Collections.singletonMap("error", e.getMessage()));
        }
    }

    //用户管理
//    @PreAuthorize("hasRole('ADMIN')")
//    @GetMapping("/userManage")
//    public String userManage(Model model) {
//        List<UserDTO> users=userService.getUsersAll();
//        model.addAttribute("users", users);
//        // 获取当前登录的用户
//        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
//        String username = authentication.getName();
//        User user = userService.findByUsername(username);
//        model.addAttribute("currentUser", user);
//        return "userManage";
//    }

    //查询当前用户信息
    @GetMapping("/getCurrentUser")
    @ResponseBody
    public ResponseEntity<UserDTO> getCurrentUser() {
        // 获取当前登录的用户
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        User user = userService.findByUsername(username);
        UserDTO userDTO=UserDTO.from(user);
        return ResponseEntity.ok(userDTO);
    }

    //权限管理
//    @GetMapping("/authorityManage")
//    public String authorityManage(Model model) {
//        List<UserDTO> users=userService.getUsersAll();
//        model.addAttribute("users", users);
//        // 获取当前登录的用户
//        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
//        String username = authentication.getName();
//        User user = userService.findByUsername(username);
//        model.addAttribute("currentUser", user);
//        return "authorityManage";
//    }
    @GetMapping("/authorityManage")
    @ResponseBody
    public ResponseEntity<Page<UserDTO>> authorityManage(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String userName,
            @RequestParam(required = false) String realName,
            @RequestParam(required = false) String email) {

        Pageable pageable = PageRequest.of(page - 1, size);
        Page<User> users = userService.getUsersAll(pageable, userName, realName,email);
        Page<UserDTO> userDTOs = users.map(UserDTO::from);

        return ResponseEntity.ok(userDTOs);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/userManage")
    @ResponseBody
    public ResponseEntity<Page<UserDTO>> userManage(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String userName,
            @RequestParam(required = false) String realName,
            @RequestParam(required = false) String email) {

        Pageable pageable = PageRequest.of(page-1, size);
        Page<User> users = userService.getUsersAll(pageable, userName, realName, email);
        Page<UserDTO> userDTOs = users.map(UserDTO::from);

        return ResponseEntity.ok(userDTOs);
    }



//    //删除用户
//    @DeleteMapping("/delete-user/{userId}")
//    public ResponseEntity<String> deleteUser(@PathVariable Long userId) {
//        try {
//            permissionChangeRequestService.createDeleteUserRequest(userId);
//            return ResponseEntity.ok("删除用户请求已提交审计员");
//        } catch (Exception e) {
//            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Failed to delete user");
//        }
//    }

    @PostMapping("/delete-user-request")
    public ResponseEntity<String> submitDeleteUserRequest(@RequestBody Map<String, Long> request) {
        // 从请求体中获取 userId
        Long userId = request.get("userId");

        logger.info("Submitting delete user request for ID: {}", userId);

        try {
            // 调用服务方法创建删除用户请求
            permissionChangeRequestService.createDeleteUserRequest(userId);

            logger.info("Delete user request for ID {} submitted successfully", userId);
            // 如果请求提交成功，返回200 OK
            return ResponseEntity.ok("删除用户请求已提交审计员");
        } catch (Exception e) {
            logger.error("Error submitting delete user request for ID: {}", userId, e);
            // 如果发生异常，返回500 Internal Server Error
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Failed to submit delete user request");
        }
    }

    @GetMapping("/updatePassword")
    public String updatePassword(Model model) {
        // 获取当前登录的用户
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        User user = userService.findByUsername(username);
        model.addAttribute("currentUser", user);
        return "forward:/spa.html";
    }

    @PostMapping("/update-role")
    public ResponseEntity<String> updateRole(@RequestParam Long userId, @RequestParam String userType) {
        try {
            userService.updateUserType(userId, userType);
            return ResponseEntity.ok("角色更新成功");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("角色更新失败");
        }
    }
    @PutMapping("/updatePassword")
    public ResponseEntity<String> updatePassword(@RequestParam Long userId, @RequestParam String password) {
        try {
            User user = userService.findByUserId(userId);

            if (user == null) {
                return ResponseEntity.status(404).body("User not found");
            }
            permissionChangeRequestService.createUpdatePasswordRequest(userId,password);

            return ResponseEntity.ok("密码更新请求已提交审计员");
            // 对新密码进行编码
//            String encodedPassword = passwordEncoder.encode(password);
//            user.setPassword(encodedPassword);
//            User updatedUser = userService.saveNewPassword(user);
//            if (updatedUser != null) {
//                return ResponseEntity.ok("密码更新成功");
//            } else {
//                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("密码更新失败");
//            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("密码更新异常");
        }
    }

    // 修改密码的接口
    @PutMapping("/change-password")
    public ResponseEntity<String> changePassword(@RequestBody ChangePasswordRequest request, Principal principal) {
        // 获取当前登录的用户
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        User user = userService.findByUsername(username);

        if (user == null) {
            return ResponseEntity.status(404).body("User not found");
        }


        // 对新密码进行编码
        String encodedPassword = passwordEncoder.encode(request.getNewPassword());
        user.setPassword(encodedPassword);

        // 保存用户并验证修改是否成功
        User updatedUser = userService.saveNewPassword(user);
        if (updatedUser != null) {
            return ResponseEntity.ok("Password changed successfully");
        } else {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Failed to change password");
        }
    }

    // 请求体的封装类
    public static class ChangePasswordRequest {
        private String newPassword;

        public String getNewPassword() {
            return newPassword;
        }

        public void setNewPassword(String newPassword) {
            this.newPassword = newPassword;
        }
    }

    @GetMapping("/change-password")
    public String showChangePasswordPage() {
        return "forward:/spa.html"; // 返回修改密码页面的模板名称
    }

//    @PostMapping("/resetPassword")
//    @ResponseBody
//    public Map<String, Object> resetPassword(
//            @RequestParam String username,
//            @RequestParam String email,
//            @RequestParam String realName) { // 新增 realName 参数
//        Map<String, Object> response = new HashMap<>();
//
//        // 验证用户名、邮箱和真实姓名
//        boolean valid = userService.validateUser(username, email, realName);
//
//        if (valid) {
//            response.put("validated", true); // 验证通过
//        } else {
//            response.put("validated", false); // 验证失败
//            response.put("error", "用户名、邮箱或姓名不正确"); // 返回错误信息
//        }
//        return response;
//    }
    @PostMapping("/verifyUser")
    @ResponseBody
    public Map<String, Object> resetPassword(@RequestBody PasswordResetRequest request) {
        Map<String, Object> response = new HashMap<>();

        // 验证用户名、邮箱和真实姓名
        boolean valid = userService.validateUser(request.getUserName(), request.getEmail(), request.getRealName());

        if (valid) {
            response.put("validated", true); // 验证通过
        } else {
            response.put("validated", false); // 验证失败
            response.put("error", "用户名、邮箱或姓名不正确"); // 返回错误信息
        }
        return response;
    }

    @GetMapping("/forgetPassword")
    public String showForgetPwForm(Model model) {
        model.addAttribute("user", new User());
        return "forward:/spa.html";
    }
    @PostMapping("/resetPassword")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> updatePassword(@RequestBody PasswordResetRequest request) {
        String username = request.getUserName();
        String newPassword = request.getNewPassword();
        Map<String, Object> response = new HashMap<>();
        System.out.println("username:" + username + "  newPassword:" + newPassword);
        // 输入验证示例
        if (username == null || newPassword == null) {
            response.put("success", false);
            response.put("message", "用户名或密码无效，请重试。");
            return ResponseEntity.badRequest().body(response);
        }
        try {
            // 调用服务更新密码
            User user = userService.updateForgetPassword(username, newPassword);
            if(user != null){
                response.put("success", true);
                response.put("message", "密码重置成功！");
            }
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            System.out.println(e.toString());
            response.put("success", false);
            response.put("message", e.getMessage() != null ? e.getMessage() : "密码重置失败，请重试。");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

}

