package com.example.labdevicebackend.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.example.labdevicebackend.dto.LoginDTO;
import com.example.labdevicebackend.dto.ProfileDTO;
import com.example.labdevicebackend.dto.RegisterDTO;
import com.example.labdevicebackend.dto.UpdatePasswordDTO;
import com.example.labdevicebackend.dto.UserDTO;
import com.example.labdevicebackend.entity.User;

import java.util.Map;

/**
 * 用户认证服务接口
 */
public interface UserService extends IService<User> {

    /**
     * 用户登录
     *
     * @param loginDTO 登录参数
     * @return token + 用户信息
     */
    Map<String, Object> login(LoginDTO loginDTO);

    /**
     * 学生注册
     *
     * @param registerDTO 注册参数
     */
    void register(RegisterDTO registerDTO);

    /**
     * 获取当前登录用户信息
     */
    User getCurrentUser();

    // ==================== 管理员：用户管理 ====================

    /**
     * 分页查询用户（按姓名模糊、角色筛选）
     */
    IPage<User> pageUsers(long page, long size, String keyword, Integer role);

    /**
     * 新增用户（学生/教师/管理员）
     */
    void addUser(UserDTO userDTO);

    /**
     * 编辑用户信息
     */
    void updateUser(UserDTO userDTO);

    /**
     * 删除用户
     */
    void deleteUser(Long id);

    /**
     * 启用/禁用用户
     */
    void updateStatus(Long id, Integer status);

    /**
     * 重置密码
     */
    void resetPassword(Long id, String newPassword);

    // ==================== 个人中心 ====================

    /**
     * 修改个人资料（姓名、电话）
     */
    void updateProfile(ProfileDTO profileDTO);

    /**
     * 修改自己的密码
     */
    void updatePassword(UpdatePasswordDTO dto);
}
