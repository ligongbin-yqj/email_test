package org.jeecg.modules.demo.emailTest;

import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 邮件跟踪器使用示例
 * 演示如何使用EnterpriseEmailTrackerNew进行邮件发送、接收和回复
 */
public class EmailTrackerUsageExample {

    public static void main(String[] args) throws Exception {
        EnterpriseEmailTrackerNew.EmailConfig emailConfig = EnterpriseEmailTrackerNew.getTencentExmailConfig();

        // ========== 示例1：发送邮件并监听回复 ==========
        System.out.println("========== 示例1：发送邮件并监听回复 ==========");
        
        // 1. 发送初始邮件
        EnterpriseEmailTrackerNew.SentEmailRecord sent = EnterpriseEmailTrackerNew.sendEnterpriseEmail(
                emailConfig,
                "1621074966@qq.com",
                "初始测试邮件新",
                "<h1>这是一封测试邮件</h1><p>请回复此邮件</p>"
        );

        if (sent == null) {
            System.err.println("发送失败，退出");
            return;
        }

        System.out.println("\n✉️ 已发送邮件，等待回复...\n");

        // 2. 启动监听服务（会自动回复一次，然后继续监听）
        EnterpriseEmailTrackerNew.ReplyMonitorService monitor = new EnterpriseEmailTrackerNew.ReplyMonitorService(
                emailConfig,
                (original, reply) -> {
                    System.out.println("\n═══════════════════════════════════════════════");
                    System.out.println("🎉 收到回复！");
                    System.out.println("═══════════════════════════════════════════════");
                    System.out.println("原邮件主题: " + original.subject);
                    System.out.println("回复人: " + reply.fromAddress);
                    System.out.println("回复时间: " + reply.replyTime);
                    System.out.println("═══════════════════════════════════════════════");
                    System.out.println("回复内容:");
                    System.out.println("───────────────────────────────────────────────");
                    System.out.println(reply.content);
                    System.out.println("═══════════════════════════════════════════════");
                    System.out.println("💡 系统将自动回复一次，然后继续监听后续回复");
                    System.out.println("═══════════════════════════════════════════════\n");
                    // 注意：自动回复逻辑已在ReplyMonitorService内部处理
                }
        );

        monitor.start(10); // 每10秒检查一次

        // 运行5分钟
        Thread.sleep(TimeUnit.MINUTES.toMillis(5));
        monitor.stop();
        System.out.println("\n测试结束");
    }

    /**
     * 示例2：手动回复特定邮件
     */
    public static void manualReplyExample(EnterpriseEmailTrackerNew.EmailConfig config) {
        // 假设已知要回复的邮件Message-ID
        String replyToMessageId = "<某个邮件的Message-ID>";
        
        // 回复该邮件
        EnterpriseEmailTrackerNew.SentEmailRecord reply = 
                EnterpriseEmailTrackerNew.replyToEmail(
                        config,
                        replyToMessageId,
                        "<h1>手动回复</h1><p>这是手动回复的内容</p>"
                );
        
        if (reply != null) {
            System.out.println("✅ 回复发送成功: " + reply.messageId);
        }
    }

    /**
     * 示例3：查询邮件记录（需要Spring环境）
     */
    public static void queryEmailRecordsExample() {
        // 注意：此示例需要在Spring环境中运行
        try {
            org.jeecg.modules.demo.emailTest.service.IEmailRecordService service = 
                    org.jeecg.common.util.SpringContextUtils.getBean(
                            org.jeecg.modules.demo.emailTest.service.IEmailRecordService.class
                    );

            // 查询所有邮件记录
            List<org.jeecg.modules.demo.emailTest.entity.EmailRecord> records = service.list();
            System.out.println("邮件记录总数: " + records.size());

            // 查询特定邮件
            org.jeecg.modules.demo.emailTest.entity.EmailRecord record = 
                    service.findByMessageId("<某个Message-ID>");
            if (record != null) {
                System.out.println("找到邮件: " + record.getSubject());
            }
        } catch (Exception e) {
            System.err.println("查询失败: " + e.getMessage());
        }
    }
}

