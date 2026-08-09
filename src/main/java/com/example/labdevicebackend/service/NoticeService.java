package com.example.labdevicebackend.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.example.labdevicebackend.dto.NoticeDTO;
import com.example.labdevicebackend.entity.Notice;

/**
 * 公告服务接口
 */
public interface NoticeService extends IService<Notice> {

    /** 分页查询公告（标题模糊搜索，按时间倒序） */
    IPage<Notice> pageNotices(long page, long size, String keyword);

    /** 发布公告（管理员） */
    void addNotice(NoticeDTO dto);

    /** 编辑公告（管理员） */
    void updateNotice(NoticeDTO dto);

    /** 删除公告（管理员） */
    void deleteNotice(Long id);
}
