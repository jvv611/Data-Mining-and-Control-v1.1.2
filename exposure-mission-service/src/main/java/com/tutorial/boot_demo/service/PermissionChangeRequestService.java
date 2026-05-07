package com.tutorial.boot_demo.service;

import com.tutorial.boot_demo.dao.PermissionChangeRequestRepository;
import com.tutorial.boot_demo.dao.UserRepository;
import com.tutorial.boot_demo.model.PermissionChangeRequest;
import com.tutorial.boot_demo.model.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

@Service
public class PermissionChangeRequestService {

    @Autowired
    private PermissionChangeRequestRepository permissionChangeRequestRepository;

    @Autowired
    private UserService userService;

    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    // 创建权限变更请求
    public void createPermissionChangeRequest(Integer userId,String realNmae, String newPermission, Integer requestedBy,String permissionType) {
        PermissionChangeRequest request = new PermissionChangeRequest();
        request.setUserId(userId);
        request.setNewPermission(newPermission);
        request.setRequestedBy(requestedBy);
        request.setPermissionType(permissionType);
        request.setStatus("PENDING");
        request.setRealName(realNmae);
        permissionChangeRequestRepository.save(request);
    }

    //注册用户权限请求
    public void createUserRequest(User user) {
        PermissionChangeRequest request = new PermissionChangeRequest();
        User admin = userService.findAdmin();
        Long id = admin.getUserId();

        request.setUserId(Math.toIntExact(id));
        request.setNewPermission("1");
        request.setRequestedBy(Math.toIntExact(id));
        request.setPermissionType("用户注册");
        request.setStatus("PENDING");
        request.setUserName(user.getUserName());
        request.setPassword(user.getPassword());
        request.setEmail(user.getEmail());
        request.setDepartment(user.getDepartment());
        request.setRealName(user.getRealName());
        permissionChangeRequestRepository.save(request);
    }

    //更新密码请求
    public void createUpdatePasswordRequest(Long userId,String password)
    {
        PermissionChangeRequest request = new PermissionChangeRequest();
        User admin = userService.findAdmin();
        String realName = userService.findUserNameById(userId);
        Long id = admin.getUserId();
        request.setUserId(Math.toIntExact(userId));
        request.setNewPermission("1");
        request.setRequestedBy(Math.toIntExact(id));
        request.setPermissionType("更改密码");
        request.setStatus("PENDING");
        request.setPassword(password);
        request.setRealName(realName);
        permissionChangeRequestRepository.save(request);
    }

    //删除用户请求
    public void createDeleteUserRequest(Long userId)
    {
        PermissionChangeRequest request = new PermissionChangeRequest();
        User admin = userService.findAdmin();
        String realName = userService.findUserNameById(userId);
        Long id = admin.getUserId();
        request.setUserId(Math.toIntExact(userId));
        request.setNewPermission("1");
        request.setRequestedBy(Math.toIntExact(id));
        request.setPermissionType("删除用户");
        request.setStatus("PENDING");
        request.setRealName(realName);
        permissionChangeRequestRepository.save(request);
    }

//    public Page<PermissionChangeRequest> findByRequestDate(Date requestDate, Pageable pageable) {
//        int offset = pageable.getPageNumber() * pageable.getPageSize();
//        int limit = pageable.getPageSize();
//        List<PermissionChangeRequest> requests = permissionChangeRequestRepository.findByRequestDate(requestDate, limit, offset);
//        long total = permissionChangeRequestRepository.countByRequestDate(requestDate);
//        return new PageImpl<>(requests, pageable, total);
//    }

    public Page<PermissionChangeRequest> findByDateRange(Date startDate, Date endDate, Pageable pageable) {
        if (startDate == null || endDate == null) {
            // 如果没有传入日期范围，则返回所有记录
            return findAll(pageable);
        }

        // 将日期转换为当天的开始和结束时间
        Calendar startCalendar = Calendar.getInstance();
        startCalendar.setTime(startDate);
        startCalendar.set(Calendar.HOUR_OF_DAY, 0);
        startCalendar.set(Calendar.MINUTE, 0);
        startCalendar.set(Calendar.SECOND, 0);
        Date startDateTime = startCalendar.getTime();

        Calendar endCalendar = Calendar.getInstance();
        endCalendar.setTime(endDate);
        endCalendar.set(Calendar.HOUR_OF_DAY, 23);
        endCalendar.set(Calendar.MINUTE, 59);
        endCalendar.set(Calendar.SECOND, 59);
        Date endDateTime = endCalendar.getTime();

        // 计算分页参数
        int limit = pageable.getPageSize();
        int offset = pageable.getPageNumber() * pageable.getPageSize();

        // 调用Repository方法进行查询
        List<PermissionChangeRequest> requests = permissionChangeRequestRepository.findByRequestDateBetween(startDateTime, endDateTime, limit, offset);
        long total = permissionChangeRequestRepository.countByRequestDateBetween(startDateTime, endDateTime);

        return new PageImpl<>(requests, pageable, total);
    }
    public Page<PermissionChangeRequest> findAll(Pageable pageable) {
        int limit = pageable.getPageSize();
        int offset = pageable.getPageNumber() * pageable.getPageSize();

        List<PermissionChangeRequest> requests = permissionChangeRequestRepository.findAllWithPagination(limit, offset);
        long total = permissionChangeRequestRepository.countAll();

        return new PageImpl<>(requests, pageable, total);
    }

    // 查找所有 PENDING 状态的请求
    public List<PermissionChangeRequest> findPendingRequests() {
        return permissionChangeRequestRepository.findByStatusOrderByRequestDateDesc("PENDING");
    }

    public List<PermissionChangeRequest> findAllRequests() {
        return permissionChangeRequestRepository.findAll();
    }

    public List<PermissionChangeRequest> findAllByRequestdate(){
        return permissionChangeRequestRepository.findAllRequestsByRequestdate();
    }

    public List<PermissionChangeRequest> findRequestsByRequestdateTop5() {
        return permissionChangeRequestRepository.findRequestsByRequestdateTop5();
    }

    // 审计员确认或拒绝请求
    public void confirmRequest(Long requestId, String action, Integer auditorId) {
        PermissionChangeRequest request = permissionChangeRequestRepository.findById(requestId).orElseThrow();
        Integer userId = request.getUserId();

        if ("APPROVE".equalsIgnoreCase(action)) {
            request.setStatus("APPROVED");
            request.setConfirmDate(LocalDateTime.now());
            if(request.getPermissionType().equalsIgnoreCase("模板"))
            {
                userService.updateTemplatePermission(userId, request.getNewPermission());
            }
            else if(request.getPermissionType().equalsIgnoreCase("白名单"))
            {
                userService.updateWhitelistPermission(userId, request.getNewPermission());
            }
            else if(request.getPermissionType().equalsIgnoreCase("告警"))
            {
                userService.updateWarningPermission(userId, request.getNewPermission());
            }
            else if(request.getPermissionType().equalsIgnoreCase("用户注册"))
            {
                User user = new User();
                user.setUserName(request.getUserName());
                user.setPassword(request.getPassword());
                user.setEmail(request.getEmail());
                user.setDepartment(request.getDepartment());
                user.setRealName(request.getRealName());
                userService.saveUser(user);
            }
            else if(request.getPermissionType().equalsIgnoreCase("更改密码"))
            {
                User user = userService.findByUserId(Long.valueOf(userId));
                // 对新密码进行编码
                String encodedPassword = passwordEncoder.encode(request.getPassword());
                user.setPassword(encodedPassword);
                userService.saveNewPassword(user);
            }
            else if(request.getPermissionType().equalsIgnoreCase("删除用户"))
            {
                userService.deleteUser(Long.valueOf(userId));
            }

            // 此处可以添加逻辑来更新用户权限
        } else if ("REJECT".equalsIgnoreCase(action)) {
            request.setStatus("REJECTED");
            request.setConfirmDate(LocalDateTime.now());
        }
        request.setConfirmedBy(auditorId);
        permissionChangeRequestRepository.save(request);
    }
}
