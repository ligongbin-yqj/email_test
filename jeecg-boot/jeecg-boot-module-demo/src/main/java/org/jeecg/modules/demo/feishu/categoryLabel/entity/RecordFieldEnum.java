package org.jeecg.modules.demo.feishu.categoryLabel.entity;

import lombok.Data;
import lombok.Getter;

@Getter
public enum RecordFieldEnum {

    SORT_NUM("排序","sortNum"),
    LABEL("标签","lablel"),
    BRAND("品牌","brand"),
    SUITABLE_PRODUCT("适合产品","suitableProduct"),
    AUDIENCE_GROUP("受众","audienceGroup"),
    CATEGORY("类目","category"),
    LABEL_TYPE("标签类型","labelType"),
    STATUS("强制更新标签状态","status"),
    VIDEO_LINK("视频链接","videoLink"),
    SCENE("场景","scene"),
    TABLE_ID("tableId","tableId"),
    EXPERT_TYPES("达人类型","expertTypes"),
    ASYC_STATUS("同步状态","asyc_status"),
    ASYC_TIME("同步时间","asyc_time"),
    OTHERS("其他","others");

    private final String fieldName;
    private final String baseName;

    RecordFieldEnum(String fieldName, String baseName) {
        this.fieldName = fieldName;
        this.baseName = baseName;
    }
}
