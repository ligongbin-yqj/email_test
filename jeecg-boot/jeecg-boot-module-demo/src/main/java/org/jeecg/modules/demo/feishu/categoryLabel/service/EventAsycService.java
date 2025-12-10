package org.jeecg.modules.demo.feishu.categoryLabel.service;

import com.lark.oapi.service.drive.v1.model.P2FileBitableRecordChangedV1;

public interface EventAsycService {

    void asycForTable(P2FileBitableRecordChangedV1 event);

    void subscribeTable();

}
