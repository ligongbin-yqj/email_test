package org.jeecg.modules.demo.emailTest.service;

import org.jeecg.modules.demo.emailTest.entity.EmailRecord;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * @Description: 邮件记录表
 * @Author: jeecg-boot
 * @Date: 2025-01-XX
 * @Version: V1.0
 */
public interface IEmailRecordService extends IService<EmailRecord> {

    /**
     * 根据Message-ID查找邮件记录
     * @param messageId 邮件Message-ID
     * @return 邮件记录
     */
    EmailRecord findByMessageId(String messageId);

    /**
     * 保存或更新邮件记录
     * @param record 邮件记录
     * @return 是否成功
     */
    boolean saveOrUpdateRecord(EmailRecord record);

    /**
     * 标记邮件已有回复
     * @param messageId 邮件Message-ID
     */
    void markAsReplied(String messageId);
}

