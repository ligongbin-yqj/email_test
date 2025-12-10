package org.jeecg.modules.demo.erpWarning.amzListingAsinSku.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.jeecg.modules.demo.erpWarning.amzListingAsinSku.entity.AmzListingAsinSku;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.jeecg.modules.demo.erpWarning.amzListingAsinSku.entity.AmzListingAsinSkuVO;

import java.util.List;

/**
 * @Description: amz_listing_asin_sku
 * @Author: jeecg-boot
 * @Date:   2025-06-18
 * @Version: V1.0
 */
@Mapper
public interface AmzListingAsinSkuMapper extends BaseMapper<AmzListingAsinSku> {

    IPage<AmzListingAsinSkuVO> buildpage(Page<AmzListingAsinSku> page, @Param("amzSellerId") String amzSellerId,@Param("sellerSku") String sellerSku,
                                         @Param("marketplaceId") String marketplaceId, @Param("asin1") String asin1, @Param("tenantId") String tenantId);

    AmzListingAsinSkuVO getdetail(String productInfoId);

    List<String> selectNames(List<String> ids);
}
