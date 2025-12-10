package org.jeecg.modules.demo.erpWarning.erpWarningRecordInfo.service;

import org.jeecg.common.api.vo.Result;
import org.jeecg.modules.demo.erpWarning.erpWarningRecordInfo.entity.ErpWarningRecordInfo;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * @Description: 通知记录表
 * @Author: jeecg-boot
 * @Date:   2025-06-19
 * @Version: V1.0
 */
public interface IErpWarningRecordInfoService extends IService<ErpWarningRecordInfo> {
    List<ErpWarningRecordInfo> listByRecordId(String id, String tenant);
}
