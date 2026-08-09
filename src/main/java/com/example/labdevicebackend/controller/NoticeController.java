package com.example.labdevicebackend.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.labdevicebackend.annotation.RequireRole;
import com.example.labdevicebackend.common.Result;
import com.example.labdevicebackend.common.RoleConstants;
import com.example.labdevicebackend.dto.NoticeDTO;
import com.example.labdevicebackend.entity.Notice;
import com.example.labdevicebackend.service.NoticeService;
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

/**
 * 公告管理接口
 */
@RestController
@RequestMapping("/api/notices")
@RequiredArgsConstructor
public class NoticeController {

    private final NoticeService noticeService;

    /**
     * 分页查询公告（所有登录用户，学生端公告列表）
     * GET /api/notices?page=1&size=10&keyword=xx
     */
    @GetMapping
    public Result<IPage<Notice>> page(@RequestParam(defaultValue = "1") long page,
                                      @RequestParam(defaultValue = "10") long size,
                                      @RequestParam(required = false) String keyword) {
        return Result.success(noticeService.pageNotices(page, size, keyword));
    }

    /**
     * 公告详情
     * GET /api/notices/{id}
     */
    @GetMapping("/{id}")
    public Result<Notice> get(@PathVariable Long id) {
        Notice notice = noticeService.getById(id);
        if (notice == null) {
            return Result.error("公告不存在");
        }
        return Result.success(notice);
    }

    /**
     * 发布公告（管理员）
     * POST /api/notices
     */
    @PostMapping
    @RequireRole(RoleConstants.ADMIN)
    public Result<Void> add(@Valid @RequestBody NoticeDTO dto) {
        noticeService.addNotice(dto);
        return Result.success("发布成功", null);
    }

    /**
     * 编辑公告（管理员）
     * PUT /api/notices
     */
    @PutMapping
    @RequireRole(RoleConstants.ADMIN)
    public Result<Void> update(@Valid @RequestBody NoticeDTO dto) {
        if (dto.getId() == null) {
            return Result.error(400, "公告ID不能为空");
        }
        noticeService.updateNotice(dto);
        return Result.success("修改成功", null);
    }

    /**
     * 删除公告（管理员）
     * DELETE /api/notices/{id}
     */
    @DeleteMapping("/{id}")
    @RequireRole(RoleConstants.ADMIN)
    public Result<Void> delete(@PathVariable Long id) {
        noticeService.deleteNotice(id);
        return Result.success("删除成功", null);
    }
}
