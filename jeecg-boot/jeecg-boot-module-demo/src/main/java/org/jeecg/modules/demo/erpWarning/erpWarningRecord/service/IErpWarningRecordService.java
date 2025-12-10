package org.jeecg.modules.demo.erpWarning.erpWarningRecord.service;

import org.jeecg.common.api.vo.Result;
import org.jeecg.modules.demo.erpWarning.erpWarningRecord.entity.ErpWarningRecord;
import com.baomidou.mybatisplus.extension.service.IService;
import org.jeecg.modules.demo.erpWarning.erpWarningRecord.entity.ErpWarningRecordDTO;
import org.jeecg.modules.demo.erpWarning.erpWarningRecord.entity.ErpWarningRecordVO;

/**
 * @Description: erp_warning_record
 * @Author: jeecg-boot
 * @Date:   2025-06-19
 * @Version: V1.0
 */
public interface IErpWarningRecordService extends IService<ErpWarningRecord> {
    void executeEveryDay(String tenant);

    Result<?> buildPageList(ErpWarningRecordDTO erpWarningRecord, Integer pageNo, Integer pageSize);

    Result<?> batchPocessed(String ids,String status);

    ErpWarningRecordVO queryById(String id);

    Result<?> edit(ErpWarningRecord erpWarningRecord);
}
