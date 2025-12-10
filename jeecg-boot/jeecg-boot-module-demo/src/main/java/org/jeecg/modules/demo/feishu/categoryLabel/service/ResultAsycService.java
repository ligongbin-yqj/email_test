package org.jeecg.modules.demo.feishu.categoryLabel.service;

import com.lark.oapi.service.drive.v1.model.P2FileBitableRecordChangedV1;
import org.jeecg.modules.demo.feishu.categoryLabel.entity.CategoryLabel;

import java.util.List;

public interface ResultAsycService {

    void resultUpdate(List<CategoryLabel> results, String accessToken, boolean isScuess, P2FileBitableRecordChangedV1 event);

    void processBackgroundTask(List<CategoryLabel> total,String accessToken);
}
