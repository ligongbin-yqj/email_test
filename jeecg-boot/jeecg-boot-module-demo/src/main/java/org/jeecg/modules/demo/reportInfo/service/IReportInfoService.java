package org.jeecg.modules.demo.reportInfo.service;

import org.jeecg.common.api.vo.Result;
import org.jeecg.modules.demo.reportInfo.entity.ReportInfo;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * @Description: 付款报告
 * @Author: jeecg-boot
 * @Date:   2025-07-01
 * @Version: V1.0
 */
public interface IReportInfoService extends IService<ReportInfo> {

    Result<?> readReport();
}
