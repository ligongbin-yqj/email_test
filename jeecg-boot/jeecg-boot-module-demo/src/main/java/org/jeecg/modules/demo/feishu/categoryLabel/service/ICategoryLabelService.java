package org.jeecg.modules.demo.feishu.categoryLabel.service;

import com.alibaba.fastjson.JSONObject;
import org.jeecg.common.api.vo.Result;
import org.jeecg.config.thirdapp.FeishuAppConfig;
import org.jeecg.modules.demo.feishu.categoryLabel.entity.CategoryLabel;
import com.baomidou.mybatisplus.extension.service.IService;

import java.io.IOException;
import java.util.List;

/**
 * @Description: 标签类目表
 * @Author: jeecg-boot
 * @Date:   2025-06-23
 * @Version: V1.0
 */
public interface ICategoryLabelService extends IService<CategoryLabel> {

    Result<?> queryByLabel(String label);

    void updateAsyc(CategoryLabel categoryLabel);

    List<String> listLabels();

    Result<?> getResultMaps();

/*
    Result<?> asycToTable();
*/

    String getAccessToken(FeishuAppConfig feishuAppConfig) throws IOException;

    CategoryLabel getCategoryLabels(CategoryLabel categoryLabel,JSONObject fields);

    void sceneUpdate(List<CategoryLabel> categoryLabels,String accessToken);

}
