package com.tutorial.boot_demo.service;

import com.tutorial.boot_demo.dao.UserRepository;
import com.tutorial.boot_demo.dto.UserDTO;
import com.tutorial.boot_demo.model.User;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    //新
    public Page<User> getUsersAll(Pageable pageable, String userName, String realName, String email) {
        int offset = pageable.getPageNumber() * pageable.getPageSize();
        int limit = pageable.getPageSize();
        List<User> users = userRepository.findByUserType("USER", limit, offset, userName, realName, email);
        long total = userRepository.countByUserType("USER", userName, realName, email);
        return new PageImpl<>(users, pageable, total);
    }

    public boolean isUsernameTaken(String username) {
        Optional<User> existingUser = userRepository.findByUserName(username);
        return existingUser.isPresent();
    }

    public void saveUser(User user) {
        // 检查用户名是否已存在
        Optional<User> existingUser = userRepository.findByUserName(user.getUserName());
        if (existingUser.isPresent()) {
            throw new IllegalArgumentException("Username already exists");
        }

        user.setPassword(passwordEncoder.encode(user.getPassword()));
        if (user.getUserType() == null) {
            user.setUserType("USER"); // 设置 user_type 的默认值
        }
        //设置用户模板权限
        user.setTemplatePer(0);
        user.setWhiteListPer(0);
        user.setWarningPer(0);

        userRepository.save(user);
    }


//    public Optional<User> findByUserName(String userName) {
//        return userRepository.findByUserName(userName);
//    }

//    public User findByUsername(String username) {
//        return userRepository.findByUserName(username)
//                .orElseThrow(() -> new UsernameNotFoundException("User not found with username: " + username));
//    }
    public User findByUsername(String username) {
        return userRepository.findByUserName(username)
                .orElse(null); // 用户不存在时返回 null
    }
    public User findByUserId(Long id) {
        return userRepository.findById(id).orElseThrow(() -> new UsernameNotFoundException("User not found with id: " + id));
    }

    public List<User> findByUserType() {
        return userRepository.findByUserType("USER");
    }

    public User findAdmin() {
        return userRepository.findByUserTypeAndUserName("ADMIN", "admin");
    }

    public String findUserNameById(Long id) {
        return userRepository.findUserNameByUserId(Math.toIntExact(id));
    }
    // 验证用户名和密码
    public boolean validateUserCredentials(String username, String password) {
        Optional<User> userOpt = userRepository.findByUserName(username);
        if (userOpt.isPresent()) {
            User user = userOpt.get();

            // 使用 PasswordEncoder 验证输入的密码和数据库中的加密密码
            if (passwordEncoder.matches(password, user.getPassword())) {
                return true; // 验证成功
            }
        }
        return false; // 用户不存在或密码不匹配
    }

    public User saveNewPassword(User user) {
        return userRepository.save(user);
    }

    public List<UserDTO> getUsersAll(){
        List<User> users=userRepository.findByUserType("USER");
        List<UserDTO> userDTOS=users.stream()
                .map(UserDTO::from)
                .toList();
        return userDTOS;
    }


    //更新用户身份
    public void updateUserType(Long userId,String userType){
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
        user.setUserType(userType);
        userRepository.save(user);
    }
    @Transactional
    public void deleteUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        userRepository.delete(user);
    }

    public boolean validateUser(String username, String email, String realName) {
        // 查询数据库，验证用户名、邮箱和姓名是否匹配
        User user = userRepository.findByUserNameAndEmailAndRealName(username, email, realName);
        return user != null; // 如果找到匹配的用户，返回 true，否则返回 false
    }

    public User updateForgetPassword(String userName, String newPassword) {
        User user = userRepository.findByUserName(userName).orElseThrow(() -> new RuntimeException("用户不存在"));
        user.setPassword(passwordEncoder.encode(newPassword));
        return userRepository.save(user);
    }

    public void updateTemplatePermission(Integer userId, String newPermission) {
        User user = findByUserId(Long.valueOf(userId));
        user.setTemplatePer(Integer.valueOf(newPermission));
        userRepository.save(user);
    }

    public void updateWhitelistPermission(Integer userId, String newPermission) {
        User user = findByUserId(Long.valueOf(userId));
        user.setWhiteListPer(Integer.valueOf(newPermission));
        userRepository.save(user);
    }

    public void updateWarningPermission(Integer userId, String newPermission) {
        User user = findByUserId(Long.valueOf(userId));
        user.setWarningPer(Integer.valueOf(newPermission));
        userRepository.save(user);
    }

    public void updateUser(User user) {
        userRepository.save(user);
    }

}
