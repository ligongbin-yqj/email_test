# 企业邮箱跟踪和回复系统

## 功能特性

1. **邮件发送**：发送企业邮箱邮件，自动生成Message-ID和相关邮件头
2. **回复监听**：自动监听并解析收到的邮件回复
3. **邮件链支持**：支持对回复邮件再次回复，维护完整的邮件链（References和In-Reply-To）
4. **数据库持久化**：使用MySQL和MyBatis Plus存储邮件记录，支持邮件历史查询
5. **兼容原有逻辑**：保持原有的发送和解析逻辑不变，向后兼容

## 数据库表结构

首先需要执行SQL脚本创建表：

```sql
-- 见 entity/email_record.sql
```

表结构说明：
- `message_id`: 邮件Message-ID（唯一标识）
- `parent_message_id`: 父邮件Message-ID（用于邮件链）
- `email_type`: 邮件类型（1-发送的邮件，2-接收的回复）
- `in_reply_to`: In-Reply-To头
- `references`: References头（邮件链）
- `has_reply`: 是否有回复

## 使用方法

### 1. 发送邮件

```java
EnterpriseEmailTrackerNew.EmailConfig config = EnterpriseEmailTrackerNew.getTencentExmailConfig();

EnterpriseEmailTrackerNew.SentEmailRecord sent = 
    EnterpriseEmailTrackerNew.sendEnterpriseEmail(
        config,
        "recipient@example.com",
        "邮件主题",
        "<h1>邮件内容</h1>"
    );
```

### 2. 监听回复

```java
EnterpriseEmailTrackerNew.ReplyMonitorService monitor = 
    new EnterpriseEmailTrackerNew.ReplyMonitorService(
        config,
        (original, reply) -> {
            // 处理收到的回复
            System.out.println("收到回复: " + reply.content);
        }
    );

monitor.start(30); // 每30秒检查一次
```

### 3. 回复邮件（新功能）

#### 方式1：通过EmailReply对象回复

```java
// 在收到回复的回调中
monitor.setCallback((original, reply) -> {
    // 对收到的回复再次回复
    EnterpriseEmailTrackerNew.SentEmailRecord replyToReply = 
        EnterpriseEmailTrackerNew.replyToEmailReply(
            config,
            reply,
            "<h1>回复内容</h1>"
        );
});
```

#### 方式2：通过Message-ID回复

```java
// 已知要回复的邮件Message-ID
String replyToMessageId = "<某个邮件的Message-ID>";

EnterpriseEmailTrackerNew.SentEmailRecord reply = 
    EnterpriseEmailTrackerNew.replyToEmail(
        config,
        replyToMessageId,
        "<h1>回复内容</h1>"
    );
```

### 4. 查询邮件记录

```java
// 需要Spring环境
IEmailRecordService service = SpringContextUtils.getBean(IEmailRecordService.class);

// 查询所有邮件
List<EmailRecord> records = service.list();

// 根据Message-ID查询
EmailRecord record = service.findByMessageId(messageId);
```

## 邮件链机制

系统自动维护邮件链关系：

1. **发送初始邮件**：
   - 生成Message-ID: `<uuid@domain>`
   - 设置References: 自己的Message-ID

2. **收到回复**：
   - 从In-Reply-To或References中识别父邮件
   - 保存回复记录，设置parent_message_id

3. **回复邮件**：
   - 设置In-Reply-To: 要回复的邮件Message-ID
   - 设置References: 完整的邮件链（原始邮件 → 中间回复 → 当前回复）
   - 自动设置主题为 "Re: 原主题"

## 邮件识别机制

系统使用三重检测机制识别回复邮件：

1. **In-Reply-To检测**：直接匹配In-Reply-To头
2. **References链检测**：遍历References中的所有Message-ID
3. **主题匹配**：当以上方法都失败时，使用主题匹配

## 配置说明

需要配置企业邮箱信息：

```java
EmailConfig config = new EmailConfig(
    "smtp.exmail.qq.com",    // SMTP服务器
    465,                      // SMTP端口
    "imap.exmail.qq.com",    // IMAP服务器
    993,                      // IMAP端口
    "your@email.com",        // 邮箱账号
    "password",              // 邮箱密码
    true                     // 是否使用SSL
);
```

## 注意事项

1. **Spring环境**：数据库功能需要在Spring环境中使用。如果直接运行main方法，数据库功能不可用，但会使用内存缓存。
2. **邮件头设置**：系统会自动设置正确的邮件头（Message-ID、In-Reply-To、References），确保邮件客户端能正确显示邮件链。
3. **数据库初始化**：首次使用前需要执行SQL脚本创建表。
4. **邮件配置**：建议将邮箱配置信息存储在配置文件中，不要硬编码。

## 示例代码

完整示例见 `EmailTrackerUsageExample.java`

