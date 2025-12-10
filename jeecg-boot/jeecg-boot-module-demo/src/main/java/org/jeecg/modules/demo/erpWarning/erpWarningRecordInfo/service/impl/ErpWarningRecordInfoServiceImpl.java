package org.jeecg.modules.demo.erpWarning.erpWarningRecordInfo.service.impl;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import org.apache.commons.lang3.StringUtils;
import org.jeecg.common.api.vo.Result;
import org.jeecg.modules.demo.erpWarning.erpWarningRecord.entity.ErpWarningRecord;
import org.jeecg.modules.demo.erpWarning.erpWarningRecordInfo.entity.ErpWarningRecordInfo;
import org.jeecg.modules.demo.erpWarning.erpWarningRecordInfo.mapper.ErpWarningRecordInfoMapper;
import org.jeecg.modules.demo.erpWarning.erpWarningRecordInfo.service.IErpWarningRecordInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * @Description: 通知记录表
 * @Author: jeecg-boot
 * @Date:   2025-06-19
 * @Version: V1.0
 */
@Service
public class ErpWarningRecordInfoServiceImpl extends ServiceImpl<ErpWarningRecordInfoMapper, ErpWarningRecordInfo> implements IErpWarningRecordInfoService {
    @Autowired
    private ErpWarningRecordInfoMapper erpWarningRecordInfoMapper;
    @Override
    public List<ErpWarningRecordInfo> listByRecordId(String id, String tenant) {
        return erpWarningRecordInfoMapper.listByRecordId(id, tenant);
    }
}
