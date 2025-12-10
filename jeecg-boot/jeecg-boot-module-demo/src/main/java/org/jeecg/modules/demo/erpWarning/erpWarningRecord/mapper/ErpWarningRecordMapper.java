package org.jeecg.modules.demo.erpWarning.erpWarningRecord.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.jeecg.modules.demo.erpWarning.erpWarningRecord.entity.ErpWarningRecord;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.jeecg.modules.demo.erpWarning.erpWarningRecord.entity.ErpWarningRecordVO;

import java.util.Date;

/**
 * @Description: erp_warning_record
 * @Author: jeecg-boot
 * @Date:   2025-06-19
 * @Version: V1.0
 */
@Mapper
public interface ErpWarningRecordMapper extends BaseMapper<ErpWarningRecord> {

    IPage<ErpWarningRecordVO> buildPageList(Page<ErpWarningRecord> page, @Param("inventoryType") String inventoryType, @Param("status") String status,@Param("tenantId") String tenantId,
                                            @Param("productInfoKey") String productInfoKey, @Param("ruleName") String ruleName, @Param("startTime") Date startTime, @Param("endTime") Date endTime);

    //ErpWarningRecordVO queryById(@Param("id")String id, @Param("tenant")String tenant);
}
