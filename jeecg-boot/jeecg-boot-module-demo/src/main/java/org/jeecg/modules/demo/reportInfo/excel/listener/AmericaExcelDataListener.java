/*
package org.jeecg.modules.demo.reportInfo.excel.listener;

import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.modules.demo.reportInfo.entity.AmericaReportInfo;
import org.jeecg.modules.demo.reportInfo.entity.ReportInfo;
import org.jeecg.modules.demo.reportInfo.service.IReportInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;




@Slf4j
@Component
public class AmericaExcelDataListener extends AnalysisEventListener<AmericaReportInfo> {

    // 缓存列表（建议不超过1000条，根据内存调整）
    private final List<AmericaReportInfo> cachedDataList = new ArrayList<>(1000);
    
    // 记录总处理行数
    private final AtomicInteger totalRowCount = new AtomicInteger(0);

    @Autowired
    private IReportInfoService reportInfoService;

    @Override
    public void invoke(AmericaReportInfo data, AnalysisContext context) {
        if (data == null) {
            return;
        }
        cachedDataList.add(data);
        totalRowCount.incrementAndGet();
        if (cachedDataList.size() >= 1000) {
            saveData();
            // 清空缓存
            cachedDataList.clear();
        }
    }



    @Override
    public void doAfterAllAnalysed(AnalysisContext context) {
        // 处理剩余未入库的数据
        if (!cachedDataList.isEmpty()) {
            saveData();
        }
        log.info("Excel数据读取完成，总处理行数：{}", totalRowCount.get());
    }

    private void saveData() {
        try {
            reportInfoService.saveBatch(cachedDataList);
            log.info("成功入库 {} 条数据", cachedDataList.size());
        } catch (Exception e) {
            log.error("批量入库失败，错误数据量：{}", cachedDataList.size(), e);
            throw new RuntimeException("数据入库失败，请检查数据格式", e);
        }
    }
}
*/
