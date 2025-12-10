package org.jeecg.modules.demo.emailTest.service.impl;

import org.jeecg.modules.demo.emailTest.entity.EmailRecord;
import org.jeecg.modules.demo.emailTest.mapper.EmailRecordMapper;
import org.jeecg.modules.demo.emailTest.service.IEmailRecordService;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

/**
 * @Description: 邮件记录表
 * @Author: jeecg-boot
 * @Date: 2025-01-XX
 * @Version: V1.0
 */
@Service
public class EmailRecordServiceImpl extends ServiceImpl<EmailRecordMapper, EmailRecord> implements IEmailRecordService {

    @Override
    public EmailRecord findByMessageId(String messageId) {
        if (messageId == null || messageId.isEmpty()) {
            return null;
        }
        LambdaQueryWrapper<EmailRecord> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(EmailRecord::getMessageId, messageId);
        queryWrapper.last("LIMIT 1");
        return this.getOne(queryWrapper);
    }

    @Override
    public boolean saveOrUpdateRecord(EmailRecord record) {
        if (record == null || record.getMessageId() == null) {
            return false;
        }
        EmailRecord existing = findByMessageId(record.getMessageId());
        if (existing != null) {
            record.setId(existing.getId());
            return this.updateById(record);
        } else {
            return this.save(record);
        }
    }

    @Override
    public void markAsReplied(String messageId) {
        if (messageId == null || messageId.isEmpty()) {
            return;
        }
        EmailRecord record = findByMessageId(messageId);
        if (record != null && (record.getHasReply() == null || record.getHasReply() == 0)) {
            record.setHasReply(1);
            this.updateById(record);
        }
    }
}

