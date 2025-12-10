package org.jeecg.modules.demo.reportInfo.controller;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.common.util.oConvertUtils;
import org.jeecg.modules.demo.reportInfo.entity.ReportInfo;
import org.jeecg.modules.demo.reportInfo.service.IReportInfoService;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;

import org.jeecgframework.poi.excel.ExcelImportUtil;
import org.jeecgframework.poi.excel.def.NormalExcelConstants;
import org.jeecgframework.poi.excel.entity.ExportParams;
import org.jeecgframework.poi.excel.entity.ImportParams;
import org.jeecgframework.poi.excel.view.JeecgEntityExcelView;
import org.jeecg.common.system.base.controller.JeecgController;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;
import org.springframework.web.servlet.ModelAndView;
import com.alibaba.fastjson.JSON;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.jeecg.common.aspect.annotation.AutoLog;

 /**
 * @Description: 付款报告
 * @Author: jeecg-boot
 * @Date:   2025-07-01
 * @Version: V1.0
 */
@Api(tags="付款报告")
@RestController
@RequestMapping("/reportInfo/reportInfo")
@Slf4j
public class ReportInfoController extends JeecgController<ReportInfo, IReportInfoService> {
	@Autowired
	private IReportInfoService reportInfoService;
	
	/**
	 * 分页列表查询
	 *
	 * @param reportInfo
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "付款报告-分页列表查询")
	@ApiOperation(value="付款报告-分页列表查询", notes="付款报告-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(ReportInfo reportInfo,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<ReportInfo> queryWrapper = QueryGenerator.initQueryWrapper(reportInfo, req.getParameterMap());
		Page<ReportInfo> page = new Page<ReportInfo>(pageNo, pageSize);
		IPage<ReportInfo> pageList = reportInfoService.page(page, queryWrapper);
		return Result.OK(pageList);
	}
	
	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "付款报告-通过id删除")
	@ApiOperation(value="付款报告-通过id删除", notes="付款报告-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		reportInfoService.removeById(id);
		return Result.OK("删除成功!");
	}

}
