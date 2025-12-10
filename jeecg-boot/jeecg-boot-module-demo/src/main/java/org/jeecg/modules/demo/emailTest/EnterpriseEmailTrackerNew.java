package org.jeecg.modules.demo.emailTest;

import javax.mail.*;
import javax.mail.internet.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.regex.*;
import org.jeecg.modules.demo.emailTest.entity.EmailRecord;
import org.jeecg.modules.demo.emailTest.service.IEmailRecordService;
import org.jeecg.common.util.SpringContextUtils;
import java.util.HashSet;
import java.util.Set;

public class EnterpriseEmailTrackerNew {
    
    // 获取EmailRecordService实例（支持Spring容器和非Spring环境）
    private static IEmailRecordService getEmailRecordService() {
        try {
            return SpringContextUtils.getBean(IEmailRecordService.class);
        } catch (Exception e) {
            // 如果不在Spring环境中（如main方法直接运行），返回null
            return null;
        }
    }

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
            saveSentRecord(record, config);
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
                try {
                    String messageId = getHeader(message, "Message-ID");
                    
                    // 跳过已处理的回复
                    if (messageId != null && processedReplies.containsKey(messageId)) {
                        continue;
                    }
                    
                    // 只处理未读或最近7天的邮件
                    if (!message.isSet(Flags.Flag.SEEN) || isRecent(message.getReceivedDate(), 7)) {

                        EmailReply reply = parseReplyMessage(message);
                        if (reply != null && reply.inReplyTo != null) {
                            replies.add(reply);
                            message.setFlag(Flags.Flag.SEEN, true); // 标记为已读
                            // 标记为已处理（parseReplyMessage内部也会标记，这里确保标记）
                            processedReplies.put(reply.replyMessageId, true);
                        }
                    }
                } catch (Exception e) {
                    System.err.println("处理邮件时出错: " + e.getMessage());
                    // 继续处理下一封邮件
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
        String messageId = getHeader(message, "Message-ID");
        
        // 如果已经处理过，直接跳过
        if (processedReplies.containsKey(messageId)) {
            System.out.println("⏭ 跳过已处理的回复邮件: " + messageId);
            return null;
        }
        
        System.out.println("\n📋 正在解析邮件: " + message.getSubject());

        String inReplyTo = getHeader(message, "In-Reply-To");
        String references = getHeader(message, "References");
        String subject = message.getSubject();
        Date replyTime = message.getReceivedDate();
        String replyFrom = getEmailFromAddress(message.getFrom()[0]);

        System.out.println("   Message-ID: " + messageId);
        System.out.println("   In-Reply-To: " + inReplyTo);
        System.out.println("   References: " + references);
        System.out.println("   Subject: " + subject);
        System.out.println("   发件人: " + replyFrom);
        System.out.println("   接收时间: " + replyTime);

        String parentMessageId = null;
        SentEmailRecord matchedOriginal = null;

        // 优先查找：从References链中倒序查找，找到最近已发送的邮件
        if (references != null && !references.isEmpty()) {
            String[] refIds = references.split("\\s+");
            // 倒序查找，优先匹配最近发送的邮件
            for (int i = refIds.length - 1; i >= 0; i--) {
                String refId = refIds[i];
                if (refId != null && !refId.isEmpty()) {
                    SentEmailRecord original = findOriginalByMessageId(refId);
                    if (original != null && original.sentTime != null) {
                        // 检查这个父邮件是否已经被自动回复过
                        if (!autoRepliedEmails.containsKey(refId)) {
                            // 验证回复时间在原邮件发送时间之后
                            if (replyTime != null && replyTime.after(original.sentTime)) {
                                // 验证回复发件人是原邮件的收件人
                                if (original.toAddress != null && original.toAddress.contains(replyFrom)) {
                                    parentMessageId = refId;
                                    matchedOriginal = original;
                                    System.out.println("✓ 通过 References 链识别（倒序）: " + refId);
                                    break;
                                }
                            }
                        } else {
                            System.out.println("   跳过已自动回复的邮件: " + refId);
                        }
                    }
                }
            }
        }

        // 如果References没找到或验证失败，尝试In-Reply-To
        if (parentMessageId == null && inReplyTo != null && !inReplyTo.isEmpty()) {
            SentEmailRecord original = findOriginalByMessageId(inReplyTo);
            if (original != null && original.sentTime != null) {
                // 检查这个父邮件是否已经被自动回复过
                if (!autoRepliedEmails.containsKey(inReplyTo)) {
                    // 验证回复时间在原邮件发送时间之后
                    if (replyTime != null && replyTime.after(original.sentTime)) {
                        // 验证回复发件人是原邮件的收件人
                        if (original.toAddress != null && original.toAddress.contains(replyFrom)) {
                            parentMessageId = inReplyTo;
                            matchedOriginal = original;
                            System.out.println("✓ 通过 In-Reply-To 直接识别");
                        }
                    }
                } else {
                    System.out.println("   跳过已自动回复的邮件（In-Reply-To）: " + inReplyTo);
                }
            }
        }

        // 最后尝试主题匹配
        if (parentMessageId == null && subject != null && (subject.startsWith("Re: ") || subject.startsWith("回复："))) {
            System.out.println("⚠ 尝试主题匹配...");
            String cleanSubject = subject.startsWith("Re: ") ? subject.substring(4).trim() : 
                                 subject.startsWith("回复：") ? subject.substring(3).trim() : subject;
            
            // 先尝试从内存缓存中查找，优先匹配最近发送且时间符合条件的
            SentEmailRecord bestMatch = null;
            long latestTime = 0;
            
            for (SentEmailRecord record : sentCache.values()) {
                if (record.subject != null && record.sentTime != null && record.toAddress != null &&
                        (cleanSubject.contains(record.subject) || record.subject.contains(cleanSubject))) {
                    // 验证回复时间在原邮件发送时间之后
                    if (replyTime != null && replyTime.after(record.sentTime)) {
                        // 验证回复发件人是原邮件的收件人
                        if (record.toAddress.contains(replyFrom)) {
                            // 优先选择最近发送的邮件
                            if (record.sentTime.getTime() > latestTime) {
                                latestTime = record.sentTime.getTime();
                                bestMatch = record;
                            }
                        }
                    }
                }
            }
            
            if (bestMatch != null) {
                parentMessageId = bestMatch.messageId;
                matchedOriginal = bestMatch;
                System.out.println("✓ 通过主题匹配（内存缓存）识别");
            } else {
                // 再尝试数据库查找
                parentMessageId = findBySubject(cleanSubject, replyTime);
                if (parentMessageId != null) {
                    matchedOriginal = findOriginalByMessageId(parentMessageId);
                    // 检查是否已被自动回复
                    if (autoRepliedEmails.containsKey(parentMessageId)) {
                        System.out.println("   跳过已自动回复的邮件（主题匹配）: " + parentMessageId);
                        parentMessageId = null;
                        matchedOriginal = null;
                    } else if (matchedOriginal != null && matchedOriginal.sentTime != null && replyTime != null) {
                        // 再次验证时间和发件人
                        if (replyTime.after(matchedOriginal.sentTime) && 
                            matchedOriginal.toAddress != null && matchedOriginal.toAddress.contains(replyFrom)) {
                            System.out.println("✓ 通过主题匹配识别");
                        } else {
                            System.out.println("   主题匹配但时间或发件人不符合，跳过: " + parentMessageId);
                            parentMessageId = null;
                            matchedOriginal = null;
                        }
                    }
                }
            }
        }

        if (parentMessageId == null || matchedOriginal == null) {
            System.out.println("✗ 不是有效的回复邮件（可能是对已自动回复邮件的回复，或时间/发件人不匹配）");
            return null;
        }

        // 构建回复对象
        EmailReply reply = new EmailReply();
        reply.replyMessageId = messageId;
        reply.inReplyTo = inReplyTo;
        reply.parentMessageId = parentMessageId;
        reply.fromAddress = replyFrom;
        reply.subject = subject;
        reply.replyTime = replyTime;
        reply.content = extractEmailContent(message);

        // 保存回复邮件到数据库
        saveReplyRecord(reply, inReplyTo, references);
        
        // 标记为已处理（避免重复解析）
        processedReplies.put(messageId, true);

        System.out.println("✅ 成功解析回复: " + reply.fromAddress);
        System.out.println("   父邮件ID: " + parentMessageId);
        System.out.println("   父邮件主题: " + matchedOriginal.subject);
        System.out.println("   父邮件发送时间: " + matchedOriginal.sentTime);
        return reply;
    }

    // 安全获取邮件头
    private static String getHeader(Message message, String headerName) throws Exception {
        String[] headers = message.getHeader(headerName);
        return headers != null && headers.length > 0 ? headers[0] : null;
    }

    // 主题匹配：遍历缓存或数据库查找相似主题，优先匹配最近发送的
    private static String findBySubject(String replySubject, Date replyTime) {
        // 先查内存缓存，优先匹配最近发送的
        SentEmailRecord bestMatch = null;
        long latestTime = 0;
        
        for (SentEmailRecord record : sentCache.values()) {
            if (record.subject != null && record.sentTime != null &&
                    (replySubject.contains(record.subject) || record.subject.contains(replySubject))) {
                // 确保回复时间在原邮件发送时间之后
                if (replyTime != null && record.sentTime.before(replyTime)) {
                    // 优先选择最近发送的邮件
                    if (record.sentTime.getTime() > latestTime) {
                        latestTime = record.sentTime.getTime();
                        bestMatch = record;
                    }
                }
            }
        }
        
        if (bestMatch != null) {
            System.out.println("   匹配到原邮件: " + bestMatch.subject);
            return bestMatch.messageId;
        }
        
        // 再查数据库，优先匹配最近发送的
        IEmailRecordService service = getEmailRecordService();
        if (service != null) {
            try {
                List<EmailRecord> records = service.list();
                EmailRecord dbBestMatch = null;
                long dbLatestTime = 0;
                
                for (EmailRecord record : records) {
                    if (record.getSubject() != null && record.getEmailType() == EmailRecord.EmailType.SENT && 
                            record.getSentTime() != null &&
                            (replySubject.contains(record.getSubject()) || record.getSubject().contains(replySubject))) {
                        // 确保回复时间在原邮件发送时间之后
                        if (replyTime != null && record.getSentTime().before(replyTime)) {
                            // 优先选择最近发送的邮件
                            if (record.getSentTime().getTime() > dbLatestTime) {
                                dbLatestTime = record.getSentTime().getTime();
                                dbBestMatch = record;
                            }
                        }
                    }
                }
                
                if (dbBestMatch != null) {
                    System.out.println("   从数据库匹配到原邮件: " + dbBestMatch.getSubject());
                    return dbBestMatch.getMessageId();
                }
            } catch (Exception e) {
                System.err.println("数据库查询失败: " + e.getMessage());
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
    // 内存缓存（用于非Spring环境或快速查找）
    private static final ConcurrentHashMap<String, SentEmailRecord> sentCache = new ConcurrentHashMap<>();
    // 接收邮件缓存（用于快速查找接收的回复）
    private static final ConcurrentHashMap<String, EmailReply> receivedCache = new ConcurrentHashMap<>();
    // 已处理的回复邮件ID（避免重复处理）
    private static final ConcurrentHashMap<String, Boolean> processedReplies = new ConcurrentHashMap<>();
    // 已自动回复的邮件ID（这些邮件的回复不再被识别，除非是对后续回复的回复）
    private static final ConcurrentHashMap<String, Boolean> autoRepliedEmails = new ConcurrentHashMap<>();
    
    // 保存发送记录到内存和数据库
    private static void saveSentRecord(SentEmailRecord record, EmailConfig config) {
        // 保存到内存缓存（保持原有逻辑）
        sentCache.put(record.messageId, record);
        System.out.println("💾 发送记录已缓存: " + record.messageId);
        
        // 保存到数据库
        IEmailRecordService service = getEmailRecordService();
        if (service != null) {
            try {
                EmailRecord emailRecord = new EmailRecord();
                emailRecord.setMessageId(record.messageId);
                emailRecord.setEmailType(EmailRecord.EmailType.SENT);
                emailRecord.setFromAddress(config.username);
                emailRecord.setToAddress(record.toAddress);
                emailRecord.setSubject(record.subject);
                emailRecord.setContent(record.content);
                emailRecord.setSentTime(record.sentTime);
                emailRecord.setHasReply(record.hasReply ? 1 : 0);
                emailRecord.setEmailConfigId(config.username);
                emailRecord.setReferences(record.messageId); // 初始邮件的References就是自己的Message-ID
                service.saveOrUpdateRecord(emailRecord);
                System.out.println("💾 发送记录已保存到数据库: " + record.messageId);
            } catch (Exception e) {
                System.err.println("保存到数据库失败: " + e.getMessage());
            }
        }
    }
    
    // 保存回复记录到数据库和内存缓存
    private static void saveReplyRecord(EmailReply reply, String inReplyTo, String references) {
        // 保存到内存缓存
        receivedCache.put(reply.replyMessageId, reply);
        System.out.println("💾 回复记录已缓存: " + reply.replyMessageId);
        
        // 保存到数据库
        IEmailRecordService service = getEmailRecordService();
        if (service != null) {
            try {
                // 从父邮件获取emailConfigId
                String emailConfigId = null;
                if (reply.parentMessageId != null) {
                    EmailRecord parentRecord = service.findByMessageId(reply.parentMessageId);
                    if (parentRecord != null) {
                        emailConfigId = parentRecord.getEmailConfigId();
                    }
                }
                
                EmailRecord emailRecord = new EmailRecord();
                emailRecord.setMessageId(reply.replyMessageId);
                emailRecord.setParentMessageId(reply.parentMessageId);
                emailRecord.setEmailType(EmailRecord.EmailType.RECEIVED);
                emailRecord.setFromAddress(reply.fromAddress);
                emailRecord.setToAddress(""); // 回复邮件的收件人在解析时可能不确定
                emailRecord.setSubject(reply.subject);
                emailRecord.setContent(reply.content);
                emailRecord.setReceivedTime(reply.replyTime);
                emailRecord.setInReplyTo(inReplyTo);
                emailRecord.setReferences(references);
                emailRecord.setHasReply(0);
                emailRecord.setEmailConfigId(emailConfigId);
                service.saveOrUpdateRecord(emailRecord);
                
                // 标记父邮件已有回复
                service.markAsReplied(reply.parentMessageId);
                System.out.println("💾 回复记录已保存到数据库: " + reply.replyMessageId);
            } catch (Exception e) {
                System.err.println("保存回复记录到数据库失败: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }
    
    public static SentEmailRecord findOriginalByMessageId(String messageId) {
        if (messageId == null || messageId.isEmpty()) {
            return null;
        }
        
        // 先查内存缓存（保持原有逻辑）
        SentEmailRecord cached = sentCache.get(messageId);
        if (cached != null) {
            return cached;
        }
        
        // 再查数据库
        IEmailRecordService service = getEmailRecordService();
        if (service != null) {
            try {
                EmailRecord record = service.findByMessageId(messageId);
                if (record != null && record.getEmailType() == EmailRecord.EmailType.SENT) {
                    SentEmailRecord sentRecord = new SentEmailRecord(
                            record.getMessageId(),
                            record.getToAddress(),
                            record.getSubject(),
                            record.getSentTime(),
                            record.getContent()
                    );
                    sentRecord.hasReply = (record.getHasReply() != null && record.getHasReply() == 1);
                    // 也放入内存缓存以便后续快速查找
                    sentCache.put(messageId, sentRecord);
                    return sentRecord;
                }
            } catch (Exception e) {
                System.err.println("数据库查询失败: " + e.getMessage());
            }
        }
        
        return null;
    }

    public static class ReplyMonitorService {
        private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
        private volatile boolean running = false;
        private final EmailConfig config;
        private final ReplyCallback callback;
        // 记录已自动回复的回复邮件，避免重复自动回复
        private final Set<String> autoRepliedMessageIds = ConcurrentHashMap.newKeySet();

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
                        // 检查是否已经自动回复过这个回复
                        if (autoRepliedMessageIds.contains(reply.replyMessageId)) {
                            System.out.println("⏭ 跳过已自动回复的邮件: " + reply.replyMessageId);
                            continue;
                        }
                        
                        SentEmailRecord original = findOriginalByMessageId(reply.parentMessageId);
                        if (original != null) {
                            System.out.println("🎯 匹配到原邮件: " + original.subject);
                            
                            // 调用回调
                            if (callback != null) {
                                callback.onReplyReceived(original, reply);
                            }
                            
                            // 自动回复一次
                            try {
                                System.out.println("📤 自动回复邮件...");
                                SentEmailRecord autoReply = replyToEmailReply(
                                        config,
                                        reply,
                                        "<h1>自动回复</h1><p>感谢您的回复，我们已经收到。</p>"
                                );
                                
                                if (autoReply != null) {
                                    System.out.println("✅ 自动回复发送成功: " + autoReply.messageId);
                                    // 标记已自动回复
                                    autoRepliedMessageIds.add(reply.replyMessageId);
                                    
                                    // 标记原始邮件为已自动回复（后续不再监听对初始邮件的回复）
                                    autoRepliedEmails.put(reply.parentMessageId, true);
                                    original.hasReply = true;
                                    
                                    // 更新数据库中的回复状态
                                    IEmailRecordService service = getEmailRecordService();
                                    if (service != null) {
                                        service.markAsReplied(reply.parentMessageId);
                                    }
                                } else {
                                    System.err.println("❌ 自动回复失败");
                                }
                            } catch (Exception e) {
                                System.err.println("❌ 自动回复异常: " + e.getMessage());
                                e.printStackTrace();
                            }
                        } else {
                            System.err.println("⚠️ 未找到原邮件，父ID: " + reply.parentMessageId);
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

    // ========== 新增：回复邮件功能 ==========
    /**
     * 回复邮件（支持邮件链）
     * @param config 邮件配置
     * @param replyToMessageId 要回复的邮件Message-ID（可以是发送的邮件或接收的回复）
     * @param htmlContent 回复内容
     * @return 发送的邮件记录
     */
    public static SentEmailRecord replyToEmail(EmailConfig config, String replyToMessageId, String htmlContent) {
        if (replyToMessageId == null || replyToMessageId.isEmpty()) {
            System.err.println("❌ 回复邮件失败: replyToMessageId为空");
            return null;
        }

        System.out.println("🔍 查找要回复的邮件, Message-ID: " + replyToMessageId);

        // 查找要回复的邮件（可能是发送的邮件或接收的回复）
        // 优先从内存缓存查找，再从数据库查找
        EmailRecord replyToRecord = null;
        EmailReply cachedReply = null;
        
        // 先查内存缓存（接收的回复）
        cachedReply = receivedCache.get(replyToMessageId);
        if (cachedReply != null) {
            System.out.println("✓ 从内存缓存找到接收的回复邮件");
            // 将EmailReply转换为EmailRecord用于后续处理
            replyToRecord = new EmailRecord();
            replyToRecord.setMessageId(cachedReply.replyMessageId);
            replyToRecord.setParentMessageId(cachedReply.parentMessageId);
            replyToRecord.setEmailType(EmailRecord.EmailType.RECEIVED);
            replyToRecord.setFromAddress(cachedReply.fromAddress);
            replyToRecord.setSubject(cachedReply.subject);
            replyToRecord.setContent(cachedReply.content);
            replyToRecord.setReceivedTime(cachedReply.replyTime);
            replyToRecord.setInReplyTo(cachedReply.inReplyTo);
        }
        
        // 如果内存缓存没找到，查数据库
        if (replyToRecord == null) {
            IEmailRecordService service = getEmailRecordService();
            if (service != null) {
                try {
                    replyToRecord = service.findByMessageId(replyToMessageId);
                    if (replyToRecord != null) {
                        System.out.println("✓ 从数据库找到邮件记录");
                    }
                } catch (Exception e) {
                    System.err.println("数据库查询失败: " + e.getMessage());
                    e.printStackTrace();
                }
            }
        }
        
        // 如果数据库也没找到，尝试从发送缓存查找
        if (replyToRecord == null) {
            SentEmailRecord sentRecord = sentCache.get(replyToMessageId);
            if (sentRecord != null) {
                System.out.println("✓ 从内存缓存找到发送的邮件");
                replyToRecord = new EmailRecord();
                replyToRecord.setMessageId(sentRecord.messageId);
                replyToRecord.setEmailType(EmailRecord.EmailType.SENT);
                replyToRecord.setToAddress(sentRecord.toAddress);
                replyToRecord.setSubject(sentRecord.subject);
                replyToRecord.setContent(sentRecord.content);
                replyToRecord.setSentTime(sentRecord.sentTime);
            }
        }

        if (replyToRecord == null) {
            System.err.println("❌ 回复邮件失败: 未找到要回复的邮件, Message-ID: " + replyToMessageId);
            System.err.println("   提示: 请确认该邮件已经发送或接收");
            return null;
        }

        // 确定收件人地址
        String toAddress;
        if (replyToRecord.getEmailType() == EmailRecord.EmailType.SENT) {
            // 回复发送的邮件，收件人是原邮件的收件人
            toAddress = replyToRecord.getToAddress();
            System.out.println("📧 回复类型: 发送的邮件 -> 收件人: " + toAddress);
        } else {
            // 回复接收的邮件，收件人是原邮件的发件人
            toAddress = replyToRecord.getFromAddress();
            System.out.println("📧 回复类型: 接收的回复 -> 收件人: " + toAddress);
        }

        // 生成回复主题
        String subject = replyToRecord.getSubject();
        if (subject != null && !subject.startsWith("Re:") && !subject.startsWith("回复：")) {
            subject = "Re:" + subject;
        } else if (subject != null && subject.startsWith("回复：")) {
            // 处理中文"回复："前缀
            subject = "Re:" + subject.substring(3);
        }

        // 构建邮件链的References
        String references = buildReferencesChain(replyToRecord);

        // 格式化回复内容，包含原始邮件内容
        String formattedContent = formatReplyContent(htmlContent, replyToRecord);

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
            message.setContent(formattedContent, "text/html;charset=UTF-8");

            // 生成唯一Message-ID
            String messageId = "<" + UUID.randomUUID().toString() + "@" + config.username.split("@")[1] + ">";
            message.setHeader("Message-ID", messageId);

            // 设置回复相关的邮件头
            message.setHeader("In-Reply-To", replyToMessageId);
            message.setHeader("References", references);
            message.setReplyTo(new InternetAddress[]{new InternetAddress(config.username)});

            System.out.println("📤 回复邮件头信息:");
            System.out.println("   From: " + config.username);
            System.out.println("   To: " + toAddress);
            System.out.println("   Reply-To: " + config.username);
            System.out.println("   Message-ID: " + messageId);
            System.out.println("   In-Reply-To: " + replyToMessageId);
            System.out.println("   References: " + references);

            Transport.send(message);

            System.out.println("✅ 回复邮件发送成功: " + subject);
            
            // 创建发送记录
            SentEmailRecord record = new SentEmailRecord(messageId, toAddress, subject, new Date(), htmlContent);
            record.hasReply = false; // 新发送的回复邮件，还没有被回复
            
            // 保存到数据库和缓存
            saveSentRecord(record, config);
            
            // 更新数据库记录，设置父邮件ID
            IEmailRecordService emailService = getEmailRecordService();
            if (emailService != null) {
                EmailRecord emailRecord = emailService.findByMessageId(messageId);
                if (emailRecord != null) {
                    emailRecord.setParentMessageId(replyToMessageId);
                    emailRecord.setInReplyTo(replyToMessageId);
                    emailRecord.setReferences(references);
                    emailService.updateById(emailRecord);
                }
            }
            
            return record;

        } catch (Exception e) {
            System.err.println("❌ 回复邮件发送失败: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    /**
     * 构建邮件链的References
     * References格式：原始邮件ID 中间回复1 中间回复2 ... 当前要回复的邮件ID
     */
    private static String buildReferencesChain(EmailRecord replyToRecord) {
        List<String> chain = new ArrayList<>();
        
        // 如果当前邮件有References，先添加已有的References链
        if (replyToRecord.getReferences() != null && !replyToRecord.getReferences().isEmpty()) {
            String[] existingRefs = replyToRecord.getReferences().split("\\s+");
            for (String ref : existingRefs) {
                if (ref != null && !ref.trim().isEmpty()) {
                    chain.add(ref.trim());
                }
            }
        }
        
        // 如果没有References或References不完整，尝试构建
        IEmailRecordService service = getEmailRecordService();
        if (chain.isEmpty() && service != null) {
            // 向上追溯构建邮件链
            String currentId = replyToRecord.getMessageId();
            Set<String> visited = new HashSet<>(); // 防止循环
            List<String> tempChain = new ArrayList<>();
            
            while (currentId != null && !currentId.isEmpty() && !visited.contains(currentId)) {
                visited.add(currentId);
                tempChain.add(0, currentId); // 添加到链的开头
                
                EmailRecord current = service.findByMessageId(currentId);
                if (current != null && current.getParentMessageId() != null) {
                    currentId = current.getParentMessageId();
                } else {
                    break;
                }
            }
            
            chain = tempChain;
        } else if (!chain.isEmpty()) {
            // 已有References，确保包含当前邮件的Message-ID（如果还没有）
            if (!chain.contains(replyToRecord.getMessageId())) {
                chain.add(replyToRecord.getMessageId());
            }
        } else {
            // 如果链为空，至少包含当前邮件的Message-ID
            chain.add(replyToRecord.getMessageId());
        }
        
        String result = String.join(" ", chain);
        System.out.println("🔗 构建的References链: " + result);
        return result;
    }

    /**
     * 根据EmailReply对象回复邮件（便捷方法）
     * @param config 邮件配置
     * @param reply 接收到的回复邮件对象
     * @param htmlContent 回复内容
     * @return 发送的邮件记录
     */
    public static SentEmailRecord replyToEmailReply(EmailConfig config, EmailReply reply, String htmlContent) {
        return replyToEmail(config, reply.replyMessageId, htmlContent);
    }

    /**
     * 格式化回复内容，包含原始邮件内容
     * @param newContent 新的回复内容
     * @param originalRecord 原始邮件记录
     * @return 格式化后的HTML内容
     */
    private static String formatReplyContent(String newContent, EmailRecord originalRecord) {
        if (originalRecord == null) {
            return newContent;
        }

        String originalContent = originalRecord.getContent();
        if (originalContent == null || originalContent.trim().isEmpty()) {
            return newContent;
        }

        // 格式化日期
        String dateStr = "";
        if (originalRecord.getSentTime() != null) {
            java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            dateStr = sdf.format(originalRecord.getSentTime());
        } else if (originalRecord.getReceivedTime() != null) {
            java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            dateStr = sdf.format(originalRecord.getReceivedTime());
        }

        // 格式化发件人信息
        String fromInfo = originalRecord.getFromAddress();
        String originalSubject = originalRecord.getSubject() != null ? originalRecord.getSubject() : "";

        // 构建HTML格式的回复内容
        StringBuilder sb = new StringBuilder();
        sb.append(newContent);
        sb.append("\n<br/><br/>\n");
        sb.append("<div style=\"border-left: 3px solid #ccc; padding-left: 10px; margin-left: 10px; color: #666;\">\n");
        sb.append("<div style=\"margin-bottom: 10px; font-size: 12px;\">\n");
        sb.append("<strong>----- 原始邮件 -----</strong><br/>\n");
        sb.append("<strong>发件人:</strong> ").append(escapeHtml(fromInfo)).append("<br/>\n");
        sb.append("<strong>日期:</strong> ").append(dateStr).append("<br/>\n");
        sb.append("<strong>主题:</strong> ").append(escapeHtml(originalSubject)).append("<br/>\n");
        sb.append("</div>\n");
        
        // 处理原始内容
        String quotedContent = originalContent;
        
        // 如果原始内容已经是HTML，直接使用；否则进行HTML转义
        if (!quotedContent.trim().startsWith("<")) {
            // 纯文本，转换为HTML
            quotedContent = escapeHtml(quotedContent);
            // 保留换行
            quotedContent = quotedContent.replace("\n", "<br/>\n");
        }
        
        sb.append("<div style=\"margin-top: 10px;\">\n");
        sb.append(quotedContent);
        sb.append("</div>\n");
        sb.append("</div>\n");

        return sb.toString();
    }

    /**
     * HTML转义
     */
    private static String escapeHtml(String text) {
        if (text == null) {
            return "";
        }
        return text.replace("&", "&amp;")
                   .replace("<", "&lt;")
                   .replace(">", "&gt;")
                   .replace("\"", "&quot;")
                   .replace("'", "&#39;");
    }
}
