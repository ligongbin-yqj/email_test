package org.jeecg.modules.quartz.job;

import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.util.DateUtils;
import org.jeecg.modules.demo.erpWarning.erpWarningRecord.service.IErpWarningRecordService;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Slf4j
@Component("WarningRuleJob")
public class WarningRuleJob implements Job {

    @Autowired
    private IErpWarningRecordService erpWarningRecordService;

    private String tenant;

    public void setParameter(String tenant) {
        this.tenant = tenant;
    }
    @Override
    public void execute(JobExecutionContext jobExecutionContext) throws JobExecutionException {
        log.info(String.format(" Jeecg-Boot 普通定时任务 SampleJob !  时间:" + DateUtils.getTimestamp()));
        erpWarningRecordService.executeEveryDay(tenant);
    }
}
