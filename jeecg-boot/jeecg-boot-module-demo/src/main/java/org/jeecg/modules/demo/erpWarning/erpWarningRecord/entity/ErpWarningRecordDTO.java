package org.jeecg.modules.demo.erpWarning.erpWarningRecord.entity;

import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

@Data
public class ErpWarningRecordDTO extends ErpWarningRecord{
    //时间范围查询
    @DateTimeFormat(pattern="yyyy-MM-dd")
    private Date startTime;
    @DateTimeFormat(pattern="yyyy-MM-dd")
    private Date endTime;
    //产品信息
    private String productInfoKey;
    //预警规则名称
    private String ruleName;
}
