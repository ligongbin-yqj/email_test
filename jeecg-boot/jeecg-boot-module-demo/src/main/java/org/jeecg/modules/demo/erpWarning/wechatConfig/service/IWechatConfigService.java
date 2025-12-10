package org.jeecg.modules.demo.erpWarning.wechatConfig.service;

import org.jeecg.common.api.vo.Result;
import org.jeecg.modules.demo.erpWarning.wechatConfig.entity.WechatConfig;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * @Description: wechat_config
 * @Author: jeecg-boot
 * @Date:   2025-06-18
 * @Version: V1.0
 */
public interface IWechatConfigService extends IService<WechatConfig> {

    Result<?> deleteById(String id);

    Result<?> deleteBatch(String ids);
}
