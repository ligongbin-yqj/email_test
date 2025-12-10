package org.jeecg.config.thirdapp;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
@ConfigurationProperties(prefix = "feishu")
public class FeishuAppConfig {
    private String appId;
    private String appSecret;
    private String appToken;
    private String tableId;
}
