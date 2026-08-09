package com.example.labdevicebackend.config;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.labdevicebackend.entity.User;
import com.example.labdevicebackend.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * 启动时初始化演示账号（幂等，只在用户表为空时写入）：
 *   admin    / 123456  管理员
 *   teacher1 / 123456  教师
 *   student1 / 123456  学生
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserMapper userMapper;

    @Override
    public void run(String... args) {
        Long count = userMapper.selectCount(new LambdaQueryWrapper<>());
        if (count != null && count > 0) {
            return;
        }
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        saveUser("admin", "系统管理员", "2", encoder);
        saveUser("teacher1", "张老师", "1", encoder);
        saveUser("student1", "李同学", "0", encoder);
        log.info("初始账号已创建：admin/teacher1/student1，密码均为 123456");
    }

    private void saveUser(String username, String name, String role, BCryptPasswordEncoder encoder) {
        User user = new User();
        user.setUsername(username);
        user.setPassword(encoder.encode("123456"));
        user.setName(name);
        user.setRole(Integer.valueOf(role));
        user.setStatus(1);
        userMapper.insert(user);
    }
}
