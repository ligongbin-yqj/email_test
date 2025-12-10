package org.jeecg.modules.demo.erpWarning.erpWarningRecord.entity;

import lombok.Data;
import org.jeecg.modules.demo.erpWarning.erpWarningRecordInfo.entity.ErpWarningRecordInfo;
import org.jeecg.modules.demo.erpWarning.amzListingAsinSku.entity.AmzListingAsinSkuVO;
import org.jeecg.modules.demo.erpWarning.invSupplierInventory.entity.InvSupplierInventory;

import java.util.List;

@Data
public class ErpWarningRecordVO extends ErpWarningRecord{
    // 预警规则名称
    private String ruleName;
    // 预警规则条件
    private String conditions;
    // 监控指标
    private String metric;
    //市场名称
    private String sellerName;
    //亚马逊商品信息
    private AmzListingAsinSkuVO amzListingAsinSku;
    //本地商品信息
    private InvSupplierInventory invSupplierInventory;
    //通知记录
    private List<ErpWarningRecordInfo> infos;
}
