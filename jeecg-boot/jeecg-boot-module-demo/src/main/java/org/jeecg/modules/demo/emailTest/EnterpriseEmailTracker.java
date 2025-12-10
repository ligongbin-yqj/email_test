package org.jeecg.modules.demo.emailTest;

import javax.mail.*;
import javax.mail.internet.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.regex.*;

public class EnterpriseEmailTracker {

    public static class SentEmailRecord {
        public String messageId;
        public String toAddress;
        public String subject;
        public Date sentTime;
        public String content;
        public boolean hasReply;

        public SentEmailRecord(String messageId, String toAddress, String subject,
                               Date sentTime, String content) {
            this.messageId = messageId;
            this.toAddress = toAddress;
            this.subject = subject;
            this.sentTime = sentTime;
            this.content = content;
            this.hasReply = false;
        }
    }

    public static class EmailReply {
        public String replyMessageId;
        public String inReplyTo;          // 原始In-Reply-To头
        public String parentMessageId;    // 新增：实际识别到的父邮件ID
        public String fromAddress;
        public String subject;
        public String content;
        public Date replyTime;
    }

    public static class EmailConfig {
        public String smtpHost;
        public int smtpPort;
        public String imapHost;
        public int imapPort;
        public String username;
        public String password;
        public boolean useSSL;

        public EmailConfig(String smtpHost, int smtpPort, String imapHost,
                           int imapPort, String username, String password, boolean useSSL) {
            this.smtpHost = smtpHost;
            this.smtpPort = smtpPort;
            this.imapHost = imapHost;
            this.imapPort = imapPort;
            this.username = username;
            this.password = password;
            this.useSSL = useSSL;
        }
    }

    // ========== 核心：企业邮箱发送==========
    public static SentEmailRecord sendEnterpriseEmail(EmailConfig config, String toAddress,
                                                      String subject, String htmlContent) {
        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.host", config.smtpHost);
        props.put("mail.smtp.port", config.smtpPort);
        props.put("mail.user", config.username);
        props.put("mail.password", config.password);

        if (config.useSSL) {
            props.put("mail.smtp.ssl.enable", "true");
            props.put("mail.smtp.ssl.checkserveridentity", "true");
        }

        Session session = Session.getInstance(props, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(config.username, config.password);
            }
        });

        try {
            MimeMessage message = new MimeMessage(session);
            message.setFrom(new InternetAddress(config.username));
            message.setRecipient(MimeMessage.RecipientType.TO, new InternetAddress(toAddress));
            message.setSubject(subject, "UTF-8");
            message.setContent(htmlContent, "text/html;charset=UTF-8");

            // 生成唯一Message-ID
            String messageId = "<" + UUID.randomUUID().toString() + "@" + config.username.split("@")[1] + ">";
            message.setHeader("Message-ID", messageId);

            // 设置回复地址
            message.setReplyTo(new InternetAddress[]{new InternetAddress(config.username)});

            // 增加References头
            message.setHeader("References", messageId);

            System.out.println("📤 邮件头信息:");
            System.out.println("   From: " + config.username);
            System.out.println("   Reply-To: " + config.username);
            System.out.println("   Message-ID: " + messageId);
            System.out.println("   References: " + messageId);

            Transport.send(message);

            System.out.println("✅ 邮件发送成功: " + subject);
            SentEmailRecord record = new SentEmailRecord(messageId, toAddress, subject, new Date(), htmlContent);
            saveSentRecord(record);
            return record;

        } catch (Exception e) {
            System.err.println("❌ 邮件发送失败: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    private static boolean isConnectionException(Exception e) {
        // 检查特定异常类型
        if (e instanceof StoreClosedException || e instanceof FolderClosedException) {
            return true;
        }
        // 检查异常消息中的关键词
        String msg = e.getMessage();
        return msg != null &&
                (msg.toLowerCase().contains("connection") ||
                        msg.toLowerCase().contains("timeout") ||
                        msg.toLowerCase().contains("closed") ||
                        msg.toLowerCase().contains("failed") ||
                        msg.toLowerCase().contains("imap"));
    }

    private static List<EmailReply> checkEnterpriseRepliesWithRetry(EmailConfig config) {
        int maxRetries = 3;
        long retryDelayMs = 5000; // 5秒基础延迟

        for (int attempt = 1; attempt <= maxRetries; attempt++) {
            try {
                return checkEnterpriseReplies(config);
            } catch (Exception e) {
                System.err.println("IMAP操作失败 (尝试 " + attempt + "/" + maxRetries + "): " + e.getMessage());

                // 如果不是连接异常或已达到最大重试次数，则停止重试
                if (!isConnectionException(e) || attempt == maxRetries) {
                    if (!isConnectionException(e)) {
                        System.err.println("非连接异常，放弃重试");
                    } else {
                        System.err.println("达到最大重试次数，放弃重试");
                    }
                    break;
                }

                // 等待后重试（指数退避）
                long waitTime = retryDelayMs * attempt;
                System.err.println("检测到连接断开，" + (waitTime / 1000) + "秒后重连...");
                try {
                    Thread.sleep(waitTime);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    return new ArrayList<>();
                }
            }
        }
        return new ArrayList<>(); // 重试失败返回空列表，保证监控服务不崩溃
    }

    // ========== 核心：IMAP接收回复（三重检测） ==========
    public static List<EmailReply> checkEnterpriseReplies(EmailConfig config) {
        List<EmailReply> replies = new ArrayList<>();

        Properties props = new Properties();
        props.put("mail.store.protocol", "imap");
        props.put("mail.imap.host", config.imapHost);
        props.put("mail.imap.port", config.imapPort);
        props.put("mail.imap.ssl.enable", String.valueOf(config.useSSL));

        try {
            Session session = Session.getInstance(props, null);
            Store store = session.getStore("imap");
            store.connect(config.username, config.password);

            Folder inbox = store.getFolder("INBOX");
            inbox.open(Folder.READ_WRITE);

            // 获取所有邮件，避免错过已读回复
            Message[] allMessages = inbox.getMessages();
            System.out.println("\n📬 收件箱总邮件数: " + allMessages.length);

            for (Message message : allMessages) {
                // 只处理未读或最近7天的邮件
                if (!message.isSet(Flags.Flag.SEEN) || isRecent(message.getReceivedDate(), 7)) {

                    EmailReply reply = parseReplyMessage(message);
                    if (reply != null && reply.inReplyTo != null) {
                        replies.add(reply);
                        message.setFlag(Flags.Flag.SEEN, true); // 标记为已读
                    }
                }
            }

            inbox.close(false);
            store.close();

        } catch (Exception e) {
            System.err.println("IMAP接收失败: " + e.getMessage());
            e.printStackTrace();
        }

        return replies;
    }

    // 判断邮件是否最近N天内
    private static boolean isRecent(Date date, int days) {
        if (date == null) return false;
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_YEAR, -days);
        return date.after(cal.getTime());
    }

    // ========== 解析邮件==========
    private static EmailReply parseReplyMessage(Message message) throws Exception {
        System.out.println("\n📋 正在解析邮件: " + message.getSubject());

        String inReplyTo = getHeader(message, "In-Reply-To");
        String references = getHeader(message, "References");
        String messageId = getHeader(message, "Message-ID");
        String subject = message.getSubject();

        System.out.println("   Message-ID: " + messageId);
        System.out.println("   In-Reply-To: " + inReplyTo);
        System.out.println("   References: " + references);
        System.out.println("   Subject: " + subject);

        String parentMessageId = null;

        if (inReplyTo != null && !inReplyTo.isEmpty()) {
            if (findOriginalByMessageId(inReplyTo) != null) {
                parentMessageId = inReplyTo;
                System.out.println("✓ 通过 In-Reply-To 直接识别");
            }
        }

        if (parentMessageId == null && references != null && !references.isEmpty()) {
            // References 包含整个邮件链，格式：原始ID 中间ID1 中间ID2 ...
            String[] refIds = references.split("\\s+");
            for (String refId : refIds) {
                if (findOriginalByMessageId(refId) != null) {
                    parentMessageId = refId;
                    System.out.println("✓ 通过 References 链识别: " + refId);
                    break;
                }
            }
        }

        if (parentMessageId == null && subject != null && subject.startsWith("Re: ")) {
            System.out.println("⚠ 尝试主题匹配...");
            parentMessageId = findBySubject(subject.substring(4).trim());
            if (parentMessageId != null) {
                System.out.println("✓ 通过主题匹配识别");
            }
        }

        if (parentMessageId == null) {
            System.out.println("✗ 不是有效的回复邮件");
            return null;
        }

        // 构建回复对象
        EmailReply reply = new EmailReply();
        reply.replyMessageId = messageId;
        reply.inReplyTo = inReplyTo;
        reply.parentMessageId = parentMessageId;
        reply.fromAddress = getEmailFromAddress(message.getFrom()[0]);
        reply.subject = subject;
        reply.replyTime = message.getReceivedDate();
        reply.content = extractEmailContent(message);

        System.out.println("✅ 成功解析回复: " + reply.fromAddress);
        System.out.println("   父邮件ID: " + parentMessageId);
        return reply;
    }

    // 安全获取邮件头
    private static String getHeader(Message message, String headerName) throws Exception {
        String[] headers = message.getHeader(headerName);
        return headers != null && headers.length > 0 ? headers[0] : null;
    }

    // 主题匹配：遍历缓存查找相似主题
    private static String findBySubject(String replySubject) {
        for (SentEmailRecord record : sentCache.values()) {
            if (record.subject != null &&
                    replySubject.contains(record.subject) ||
                    record.subject.contains(replySubject)) {
                System.out.println("   匹配到原邮件: " + record.subject);
                return record.messageId;
            }
        }
        return null;
    }

    private static String getEmailFromAddress(Address address) {
        String addrStr = address.toString();
        Pattern pattern = Pattern.compile("[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}");
        Matcher matcher = pattern.matcher(addrStr);
        return matcher.find() ? matcher.group() : addrStr;
    }
    private static String extractEmailContent(Part part) throws Exception {
        if (part.isMimeType("text/plain")) {
            return (String) part.getContent();
        } else if (part.isMimeType("text/html")) {
            return (String) part.getContent(); // 可添加HTML转文本逻辑
        } else if (part.isMimeType("multipart/*")) {
            Multipart multipart = (Multipart) part.getContent();
            for (int i = 0; i < multipart.getCount(); i++) {
                String content = extractEmailContent(multipart.getBodyPart(i));
                if (content != null && !content.isEmpty()) return content;
            }
        }
        return "";
    }
    private static final ConcurrentHashMap<String, SentEmailRecord> sentCache = new ConcurrentHashMap<>();
    private static void saveSentRecord(SentEmailRecord record) {
        sentCache.put(record.messageId, record);
        System.out.println("💾 发送记录已缓存: " + record.messageId);
    }
    public static SentEmailRecord findOriginalByMessageId(String messageId) {
        return sentCache.get(messageId);
    }

    public static class ReplyMonitorService {
        private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
        private volatile boolean running = false;
        private final EmailConfig config;
        private final ReplyCallback callback;

        public interface ReplyCallback {
            void onReplyReceived(SentEmailRecord original, EmailReply reply);
        }

        public ReplyMonitorService(EmailConfig config, ReplyCallback callback) {
            this.config = config;
            this.callback = callback;
        }

        public void start() {
            start(30);
        }

        public void start(int intervalSeconds) {
            if (running) return;
            running = true;

            scheduler.scheduleWithFixedDelay(() -> {
                try {
                    List<EmailReply> replies = checkEnterpriseRepliesWithRetry(config);
                    System.out.println("🔍 本轮检查找到 " + replies.size() + " 封回复");

                    for (EmailReply reply : replies) {
                        SentEmailRecord original = findOriginalByMessageId(reply.parentMessageId);
                        if (original != null) {
                            System.out.println("🎯 匹配到原邮件: " + original.subject);
                            if (callback != null) {
                                callback.onReplyReceived(original, reply);
                            }
                            original.hasReply = true;
                        } else {
                            System.err.println("⚠️ 未找到原邮件，父ID: " + reply.parentMessageId); // 日志更清晰
                        }
                    }
                } catch (Exception e) {
                    System.err.println("轮询异常: " + e.getMessage());
                    e.printStackTrace();
                }
            }, 0, intervalSeconds, TimeUnit.SECONDS);
        }

        public void stop() {
            running = false;
            scheduler.shutdown();
            try {
                if (!scheduler.awaitTermination(60, TimeUnit.SECONDS)) {
                    scheduler.shutdownNow();
                }
            } catch (InterruptedException e) {
                scheduler.shutdownNow();
            }
        }
    }

    public static EmailConfig getTencentExmailConfig() {
        return new EmailConfig(
                "smtp.exmail.qq.com", 465,
                "imap.exmail.qq.com", 993,
                "ligongbin@ylwlkjszyxgs.wecom.work",
                "9WAfeXafp43wSysN",
                true
        );
    }

    public static void main(String[] args) throws Exception {
        EmailConfig emailConfig = getTencentExmailConfig();

        // 1. 发送测试邮件
        SentEmailRecord sent = sendEnterpriseEmail(
                emailConfig,
                "1621074966@qq.com",
                "诊断测试邮件",
                "<h1>请直接回复此邮件测试</h1><p>不要转发，不要新建邮件</p>"
        );

        if (sent == null) {
            System.err.println("发送失败，退出");
            return;
        }

        System.out.println("\n✉️ 已发送测试邮件，请在5分钟内回复到: " + emailConfig.username);
        System.out.println("启动高频监听（10秒轮询）...\n");

        // 2. 启动高频监听
        ReplyMonitorService monitor = new ReplyMonitorService(emailConfig,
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

                    String cleanContent = cleanHtmlContent(reply.content);
                    System.out.println(cleanContent);
                    System.out.println("═══════════════════════════════════════════════\n");
                }
        );

        monitor.start(10);

        // 运行5分钟自动退出
        Thread.sleep(TimeUnit.MINUTES.toMillis(5));
        monitor.stop();
        System.out.println("\n测试结束");
    }

    private static String cleanHtmlContent(String htmlContent) {
        if (htmlContent == null || htmlContent.trim().isEmpty()) {
            return "[无内容]";
        }

        // 如果是纯文本直接返回
        if (!htmlContent.trim().startsWith("<")) {
            return htmlContent.trim();
        }

        // 简单清理HTML标签
        String clean = htmlContent.replaceAll("<[^>]*>", " ");
        clean = clean.replaceAll("&nbsp;", " ");
        clean = clean.replaceAll("&lt;", "<");
        clean = clean.replaceAll("&gt;", ">");
        clean = clean.replaceAll("&amp;", "&");
        clean = clean.replaceAll("\\s+", " ").trim();

        // 限制长度
        if (clean.length() > 1000) {
            clean = clean.substring(0, 1000) + "... [内容已截断]";
        }

        return clean;
    }
}
