package org.jeecg.common.constant;


public class ErpWarningConstant {
    //商品类型
    public static final String LOCAL = "local";
    public static final String AMAZON = "amazon";

    //预警记录处理状态
    public static final String UNPROCESSED = "UNPROCESSED";
    public static final String PROCESSED = "PROCESSED";

    //规则条件对比类型
    public static final String GREATER_THAN = "GREATER_THAN";
    public static final String LESS_THAN = "LESS_THAN";

    //删除标志
    public static final Integer DELETED = 1;
    public static final Integer NOT_DELETED = 0;

    //规则状态
    public static final String ENABLED = "enable";
    public static final String DISABLED = "disable";
}
