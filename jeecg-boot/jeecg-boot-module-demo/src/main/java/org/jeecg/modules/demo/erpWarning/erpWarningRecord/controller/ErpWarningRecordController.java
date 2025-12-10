package org.jeecg.modules.demo.erpWarning.erpWarningRecord.controller;

import java.util.Arrays;
import java.util.List;
import javax.servlet.http.HttpServletRequest;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import org.apache.commons.lang3.StringUtils;
import org.jeecg.boot.starter.lock.annotation.JRepeat;
import org.jeecg.common.api.vo.Result;
import org.jeecg.config.mybatis.TenantContext;
import org.jeecg.modules.demo.erpWarning.erpWarningRecord.entity.ErpWarningRecord;
import org.jeecg.modules.demo.erpWarning.erpWarningRecord.entity.ErpWarningRecordDTO;
import org.jeecg.modules.demo.erpWarning.erpWarningRecord.entity.ErpWarningRecordVO;
import org.jeecg.modules.demo.erpWarning.erpWarningRecord.service.IErpWarningRecordService;

import lombok.extern.slf4j.Slf4j;

import org.jeecg.modules.demo.erpWarning.erpWarningRecordInfo.entity.ErpWarningRecordInfo;
import org.jeecg.modules.demo.erpWarning.erpWarningRecordInfo.service.IErpWarningRecordInfoService;
import org.jeecg.common.system.base.controller.JeecgController;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.jeecg.common.aspect.annotation.AutoLog;

 /**
 * @Description: erp_warning_record
 * @Author: jeecg-boot
 * @Date:   2025-06-19
 * @Version: V1.0
 */
@Api(tags="erp_warning_record")
@RestController
@RequestMapping("/erpWarningRecord")
@Slf4j
public class ErpWarningRecordController extends JeecgController<ErpWarningRecord, IErpWarningRecordService> {
	@Autowired
	private IErpWarningRecordService erpWarningRecordService;
	
	/**
	 * 分页列表查询
	 *
	 * @param erpWarningRecord
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "erp_warning_record-分页列表查询")
	@ApiOperation(value="erp_warning_record-分页列表查询", notes="erp_warning_record-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(ErpWarningRecordDTO erpWarningRecord,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		return erpWarningRecordService.buildPageList(erpWarningRecord, pageNo, pageSize);
	}

	
	/**
	 *  编辑
	 *
	 * @param erpWarningRecord
	 * @return
	 */
	@AutoLog(value = "erp_warning_record-编辑")
	@ApiOperation(value="erp_warning_record-编辑", notes="erp_warning_record-编辑")
	@JRepeat(lockKey = "erpWarningRecordEdit", lockTime = 3)
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody ErpWarningRecord erpWarningRecord) {
		return erpWarningRecordService.edit(erpWarningRecord);
	}

	 /**
	  *  批量处理
	  *
	  * @param erpWarningRecord
	  * @return
	  */
	 @AutoLog(value = "erp_warning_record-批量处理")
	 @ApiOperation(value="erp_warning_record-批量处理", notes="erp_warning_record-批量处理")
	 @PutMapping(value = "/batchPocessed")
	 public Result<?> batchPocessed(String ids,String status) {
		 if (org.apache.commons.lang3.StringUtils.isBlank(ids)){
			 return Result.error("请选择要处理数据");
		 }
		 return erpWarningRecordService.batchPocessed(ids,status);
	 }

	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "erp_warning_record-通过id查询")
	@ApiOperation(value="erp_warning_record-通过id查询", notes="erp_warning_record-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		if(StringUtils.isEmpty(id)) {
			return Result.error("参数不能为空");
		}
		ErpWarningRecordVO erpWarningRecord = erpWarningRecordService.queryById(id);
		if(erpWarningRecord==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(erpWarningRecord);
	}

}
