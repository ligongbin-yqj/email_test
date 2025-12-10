package org.jeecg.modules.demo.reportInfo.service.impl;

import org.jeecg.common.api.vo.Result;
import org.jeecg.modules.demo.reportInfo.entity.ReportInfo;
import org.jeecg.modules.demo.reportInfo.mapper.ReportInfoMapper;
import org.jeecg.modules.demo.reportInfo.service.IReportInfoService;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

/**
 * @Description: 付款报告
 * @Author: jeecg-boot
 * @Date:   2025-07-01
 * @Version: V1.0
 */
@Service
public class ReportInfoServiceImpl extends ServiceImpl<ReportInfoMapper, ReportInfo> implements IReportInfoService {

    @Override
    public Result<?> readReport() {
        return null;
    }
}
