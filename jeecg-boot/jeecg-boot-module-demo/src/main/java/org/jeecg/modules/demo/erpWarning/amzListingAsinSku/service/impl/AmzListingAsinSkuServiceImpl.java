package org.jeecg.modules.demo.erpWarning.amzListingAsinSku.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.jeecg.common.api.vo.Result;
import org.jeecg.modules.demo.erpWarning.amzListingAsinSku.entity.AmzListingAsinSku;
import org.jeecg.modules.demo.erpWarning.amzListingAsinSku.mapper.AmzListingAsinSkuMapper;
import org.jeecg.modules.demo.erpWarning.amzListingAsinSku.service.IAmzListingAsinSkuService;
import org.jeecg.modules.demo.erpWarning.amzListingAsinSku.entity.AmzListingAsinSkuVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import java.util.Collections;
import java.util.List;

/**
 * @Description: amz_listing_asin_sku
 * @Author: jeecg-boot
 * @Date:   2025-06-18
 * @Version: V1.0
 */
@Service
public class AmzListingAsinSkuServiceImpl extends ServiceImpl<AmzListingAsinSkuMapper, AmzListingAsinSku> implements IAmzListingAsinSkuService {

    @Autowired
    private AmzListingAsinSkuMapper amzListingAsinSkuMapper;
    @Override
    public Result<?> buildpage(AmzListingAsinSku amzListingAsinSku, Page<AmzListingAsinSku> page) {
        IPage<AmzListingAsinSkuVO> pageList =amzListingAsinSkuMapper.buildpage(page,amzListingAsinSku.getAmzSellerId(),
                amzListingAsinSku.getSellerSku(),amzListingAsinSku.getMarketplaceId(),amzListingAsinSku.getAsin1(), amzListingAsinSku.getTenantId());
        return Result.OK(pageList);
    }

    @Override
    public AmzListingAsinSkuVO getdetail(String productInfoId) {
        return amzListingAsinSkuMapper.getdetail(productInfoId);
    }

    @Override
    public List<String> selectNames(List<String> list) {
       return amzListingAsinSkuMapper.selectNames(list);
    }
}
