package com.example.labdevicebackend.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.labdevicebackend.annotation.RequireRole;
import com.example.labdevicebackend.common.Result;
import com.example.labdevicebackend.common.RoleConstants;
import com.example.labdevicebackend.dto.ProfileDTO;
import com.example.labdevicebackend.dto.UpdatePasswordDTO;
import com.example.labdevicebackend.dto.UserDTO;
import com.example.labdevicebackend.entity.User;
import com.example.labdevicebackend.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * 用户管理接口
 * 管理端接口通过 @RequireRole(RoleConstants.ADMIN) 限制仅管理员可访问
 */
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    // ==================== 管理员：用户管理 ====================

    /**
     * 分页查询用户
     * GET /api/users?page=1&size=10&keyword=xx&role=0
     */
    @GetMapping
    @RequireRole(RoleConstants.ADMIN)
    public Result<IPage<User>> page(@RequestParam(defaultValue = "1") long page,
                                    @RequestParam(defaultValue = "10") long size,
                                    @RequestParam(required = false) String keyword,
                                    @RequestParam(required = false) Integer role) {
        return Result.success(userService.pageUsers(page, size, keyword, role));
    }

    /**
     * 教师列表（管理员分配实验室时下拉选择用）
     * GET /api/users/teachers
     */
    @GetMapping("/teachers")
    @RequireRole(RoleConstants.ADMIN)
    public Result<List<User>> teachers() {
        return Result.success(userService.list(new LambdaQueryWrapper<User>()
                .eq(User::getRole, RoleConstants.TEACHER)
                .eq(User::getStatus, 1)));
    }

    /**
     * 查询单个用户
     * GET /api/users/{id}
     */
    @GetMapping("/{id}")
    @RequireRole(RoleConstants.ADMIN)
    public Result<User> get(@PathVariable Long id) {
        return Result.success(userService.getById(id));
    }

    /**
     * 新增用户
     * POST /api/users
     */
    @PostMapping
    @RequireRole(RoleConstants.ADMIN)
    public Result<Void> add(@Valid @RequestBody UserDTO userDTO) {
        userService.addUser(userDTO);
        return Result.success("新增成功", null);
    }

    /**
     * 编辑用户
     * PUT /api/users
     */
    @PutMapping
    @RequireRole(RoleConstants.ADMIN)
    public Result<Void> update(@Valid @RequestBody UserDTO userDTO) {
        if (userDTO.getId() == null) {
            return Result.error(400, "用户ID不能为空");
        }
        userService.updateUser(userDTO);
        return Result.success("修改成功", null);
    }

    /**
     * 删除用户
     * DELETE /api/users/{id}
     */
    @DeleteMapping("/{id}")
    @RequireRole(RoleConstants.ADMIN)
    public Result<Void> delete(@PathVariable Long id) {
        userService.deleteUser(id);
        return Result.success("删除成功", null);
    }

    /**
     * 启用/禁用用户
     * PUT /api/users/{id}/status  body: {"status": 0}
     */
    @PutMapping("/{id}/status")
    @RequireRole(RoleConstants.ADMIN)
    public Result<Void> updateStatus(@PathVariable Long id, @RequestBody Map<String, Integer> body) {
        userService.updateStatus(id, body.get("status"));
        return Result.success("操作成功", null);
    }

    /**
     * 重置密码（不传 newPassword 默认重置为 123456）
     * PUT /api/users/{id}/password/reset  body: {"newPassword": "xxx"}
     */
    @PutMapping("/{id}/password/reset")
    @RequireRole(RoleConstants.ADMIN)
    public Result<Void> resetPassword(@PathVariable Long id,
                                      @RequestBody(required = false) Map<String, String> body) {
        String newPassword = body == null ? null : body.get("newPassword");
        userService.resetPassword(id, newPassword);
        return Result.success("密码已重置", null);
    }

    // ==================== 个人中心（所有登录角色可用） ====================

    /**
     * 修改个人资料
     * PUT /api/users/profile
     */
    @PutMapping("/profile")
    public Result<Void> updateProfile(@Valid @RequestBody ProfileDTO profileDTO) {
        userService.updateProfile(profileDTO);
        return Result.success("资料修改成功", null);
    }

    /**
     * 修改自己的密码
     * PUT /api/users/password
     */
    @PutMapping("/password")
    public Result<Void> updatePassword(@Valid @RequestBody UpdatePasswordDTO dto) {
        userService.updatePassword(dto);
        return Result.success("密码修改成功", null);
    }
}
