package org.jeecg.modules.demo.erpWarning.amzListingAsinSku.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.jeecg.common.api.vo.Result;
import org.jeecg.modules.demo.erpWarning.amzListingAsinSku.entity.AmzListingAsinSku;
import com.baomidou.mybatisplus.extension.service.IService;
import org.jeecg.modules.demo.erpWarning.amzListingAsinSku.entity.AmzListingAsinSkuVO;

import java.util.List;

/**
 * @Description: amz_listing_asin_sku
 * @Author: jeecg-boot
 * @Date:   2025-06-18
 * @Version: V1.0
 */
public interface IAmzListingAsinSkuService extends IService<AmzListingAsinSku> {

    Result<?> buildpage(AmzListingAsinSku amzListingAsinSku, Page<AmzListingAsinSku> page);

    AmzListingAsinSkuVO getdetail(String productInfoId);

    List<String> selectNames(List<String> list);
}
