package org.jeecg.modules.demo.product.service.impl;

import org.jeecg.modules.demo.product.entity.TestProduct;
import org.jeecg.modules.demo.product.mapper.TestProductMapper;
import org.jeecg.modules.demo.product.service.ITestProductService;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

/**
 * @Description: 商品表
 * @Author: jeecg-boot
 * @Date:   2025-06-16
 * @Version: V1.0
 */
@Service
public class TestProductServiceImpl extends ServiceImpl<TestProductMapper, TestProduct> implements ITestProductService {

}
