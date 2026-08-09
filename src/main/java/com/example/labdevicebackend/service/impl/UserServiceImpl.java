package com.example.labdevicebackend.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.labdevicebackend.common.BusinessException;
import com.example.labdevicebackend.common.RoleConstants;
import com.example.labdevicebackend.dto.LoginDTO;
import com.example.labdevicebackend.dto.ProfileDTO;
import com.example.labdevicebackend.dto.RegisterDTO;
import com.example.labdevicebackend.dto.UpdatePasswordDTO;
import com.example.labdevicebackend.dto.UserDTO;
import com.example.labdevicebackend.entity.User;
import com.example.labdevicebackend.mapper.UserMapper;
import com.example.labdevicebackend.service.UserService;
import com.example.labdevicebackend.utils.JwtUtils;
import com.example.labdevicebackend.utils.UserContext;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * 用户认证服务实现
 */
@Service
@RequiredArgsConstructor
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    private final JwtUtils jwtUtils;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Override
    public Map<String, Object> login(LoginDTO loginDTO) {
        User user = getOne(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, loginDTO.getUsername().trim()));
        if (user == null || !passwordEncoder.matches(loginDTO.getPassword(), user.getPassword())) {
            throw new BusinessException("用户名或密码错误");
        }
        if (user.getStatus() != null && user.getStatus() == 0) {
            throw new BusinessException("账号已被禁用，请联系管理员");
        }
        String token = jwtUtils.generateToken(user);
        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("user", user);
        return result;
    }

    @Override
    public void register(RegisterDTO registerDTO) {
        // 用户名唯一性校验
        Long count = lambdaQuery().eq(User::getUsername, registerDTO.getUsername().trim()).count();
        if (count != null && count > 0) {
            throw new BusinessException("用户名已存在");
        }
        User user = new User();
        user.setUsername(registerDTO.getUsername().trim());
        user.setPassword(passwordEncoder.encode(registerDTO.getPassword()));
        user.setName(registerDTO.getName().trim());
        user.setPhone(registerDTO.getPhone());
        // 注册仅允许学生角色，防止越权注册为教师/管理员
        user.setRole(RoleConstants.STUDENT);
        user.setStatus(1);
        save(user);
    }

    @Override
    public User getCurrentUser() {
        return UserContext.get();
    }

    // ==================== 管理员：用户管理 ====================

    @Override
    public IPage<User> pageUsers(long page, long size, String keyword, Integer role) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(User::getName, keyword.trim())
                    .or().like(User::getUsername, keyword.trim()));
        }
        if (role != null) {
            wrapper.eq(User::getRole, role);
        }
        wrapper.orderByDesc(User::getCreateTime);
        return page(new Page<>(page, size), wrapper);
    }

    @Override
    public void addUser(UserDTO userDTO) {
        if (!StringUtils.hasText(userDTO.getPassword())) {
            throw new BusinessException("新增用户必须设置密码");
        }
        checkUsernameUnique(userDTO.getUsername().trim(), null);
        User user = new User();
        user.setUsername(userDTO.getUsername().trim());
        user.setPassword(passwordEncoder.encode(userDTO.getPassword()));
        user.setName(userDTO.getName().trim());
        user.setPhone(userDTO.getPhone());
        user.setRole(userDTO.getRole());
        user.setStatus(1);
        save(user);
    }

    @Override
    public void updateUser(UserDTO userDTO) {
        User user = getById(userDTO.getId());
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        checkUsernameUnique(userDTO.getUsername().trim(), user.getId());
        user.setUsername(userDTO.getUsername().trim());
        user.setName(userDTO.getName().trim());
        user.setPhone(userDTO.getPhone());
        user.setRole(userDTO.getRole());
        // 传了新密码则同步修改
        if (StringUtils.hasText(userDTO.getPassword())) {
            user.setPassword(passwordEncoder.encode(userDTO.getPassword()));
        }
        updateById(user);
    }

    @Override
    public void deleteUser(Long id) {
        if (id.equals(UserContext.getUserId())) {
            throw new BusinessException("不能删除当前登录账号");
        }
        if (getById(id) == null) {
            throw new BusinessException("用户不存在");
        }
        removeById(id);
    }

    @Override
    public void updateStatus(Long id, Integer status) {
        if (status == null || (status != 0 && status != 1)) {
            throw new BusinessException("状态取值只能为0或1");
        }
        if (id.equals(UserContext.getUserId())) {
            throw new BusinessException("不能禁用当前登录账号");
        }
        User user = getById(id);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        user.setStatus(status);
        updateById(user);
    }

    @Override
    public void resetPassword(Long id, String newPassword) {
        String pwd = StringUtils.hasText(newPassword) ? newPassword : "123456";
        User user = getById(id);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        user.setPassword(passwordEncoder.encode(pwd));
        updateById(user);
    }

    // ==================== 个人中心 ====================

    @Override
    public void updateProfile(ProfileDTO profileDTO) {
        User user = getById(UserContext.getUserId());
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        user.setName(profileDTO.getName().trim());
        user.setPhone(profileDTO.getPhone());
        updateById(user);
    }

    @Override
    public void updatePassword(UpdatePasswordDTO dto) {
        User user = getById(UserContext.getUserId());
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        if (!passwordEncoder.matches(dto.getOldPassword(), user.getPassword())) {
            throw new BusinessException("原密码错误");
        }
        user.setPassword(passwordEncoder.encode(dto.getNewPassword()));
        updateById(user);
    }

    /**
     * 校验用户名唯一性（排除自身）
     */
    private void checkUsernameUnique(String username, Long excludeId) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<User>()
                .eq(User::getUsername, username);
        if (excludeId != null) {
            wrapper.ne(User::getId, excludeId);
        }
        if (count(wrapper) > 0) {
            throw new BusinessException("用户名已存在");
        }
    }
}
