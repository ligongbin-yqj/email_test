package org.jeecg.modules.demo.erpWarning.erpWarningRecordInfo.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.jeecg.modules.demo.erpWarning.erpWarningRecordInfo.entity.ErpWarningRecordInfo;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import java.util.List;

/**
 * @Description: 通知记录表
 * @Author: jeecg-boot
 * @Date:   2025-06-19
 * @Version: V1.0
 */
@Mapper
public interface ErpWarningRecordInfoMapper extends BaseMapper<ErpWarningRecordInfo> {

    List<ErpWarningRecordInfo> listByRecordId(String id, String tenant);
}
