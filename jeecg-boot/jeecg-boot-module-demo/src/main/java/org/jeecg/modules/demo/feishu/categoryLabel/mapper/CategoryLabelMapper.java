package org.jeecg.modules.demo.feishu.categoryLabel.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.jeecg.modules.demo.feishu.categoryLabel.entity.CategoryLabel;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * @Description: 标签类目表
 * @Author: jeecg-boot
 * @Date:   2025-06-23
 * @Version: V1.0
 */
@Mapper
public interface CategoryLabelMapper extends BaseMapper<CategoryLabel> {

    List<String> listLabels();

}
