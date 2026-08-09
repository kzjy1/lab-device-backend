package com.example.labdevicebackend.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.labdevicebackend.common.BusinessException;
import com.example.labdevicebackend.dto.NoticeDTO;
import com.example.labdevicebackend.entity.Notice;
import com.example.labdevicebackend.mapper.NoticeMapper;
import com.example.labdevicebackend.service.NoticeService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;

/**
 * 公告服务实现
 */
@Service
public class NoticeServiceImpl extends ServiceImpl<NoticeMapper, Notice> implements NoticeService {

    @Override
    public IPage<Notice> pageNotices(long page, long size, String keyword) {
        LambdaQueryWrapper<Notice> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.like(Notice::getTitle, keyword.trim());
        }
        wrapper.orderByDesc(Notice::getCreateTime);
        return page(new Page<>(page, size), wrapper);
    }

    @Override
    public void addNotice(NoticeDTO dto) {
        Notice notice = new Notice();
        notice.setTitle(dto.getTitle().trim());
        notice.setContent(dto.getContent());
        notice.setCreateTime(LocalDateTime.now());
        save(notice);
    }

    @Override
    public void updateNotice(NoticeDTO dto) {
        Notice notice = getById(dto.getId());
        if (notice == null) {
            throw new BusinessException("公告不存在");
        }
        notice.setTitle(dto.getTitle().trim());
        notice.setContent(dto.getContent());
        updateById(notice);
    }

    @Override
    public void deleteNotice(Long id) {
        if (getById(id) == null) {
            throw new BusinessException("公告不存在");
        }
        removeById(id);
    }
}
