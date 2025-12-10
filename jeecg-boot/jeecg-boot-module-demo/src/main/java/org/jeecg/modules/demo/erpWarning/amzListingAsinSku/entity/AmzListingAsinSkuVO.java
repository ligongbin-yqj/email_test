package org.jeecg.modules.demo.erpWarning.amzListingAsinSku.entity;

import lombok.Data;

@Data
public class AmzListingAsinSkuVO extends AmzListingAsinSku {
    //预警状态
    private Integer warnStatus;
    //店铺名称
    private String sellerName;
    //市场名称
    private String marketName;
}
