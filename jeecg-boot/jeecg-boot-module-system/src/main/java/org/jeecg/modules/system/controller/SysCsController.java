package org.jeecg.modules.system.controller;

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
import org.jeecg.modules.system.entity.SysCs;
import org.jeecg.modules.system.service.ISysCsService;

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
 * @Description: 测试表
 * @Author: jeecg-boot
 * @Date:   2025-05-30
 * @Version: V1.0
 */
@Api(tags="测试表")
@RestController
@RequestMapping("/system/sysCs")
@Slf4j
public class SysCsController extends JeecgController<SysCs, ISysCsService> {
	@Autowired
	private ISysCsService sysCsService;
	
	/**
	 * 分页列表查询
	 *
	 * @param sysCs
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "测试表-分页列表查询")
	@ApiOperation(value="测试表-分页列表查询", notes="测试表-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(SysCs sysCs,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<SysCs> queryWrapper = QueryGenerator.initQueryWrapper(sysCs, req.getParameterMap());
		Page<SysCs> page = new Page<SysCs>(pageNo, pageSize);
		IPage<SysCs> pageList = sysCsService.page(page, queryWrapper);
		return Result.OK(pageList);
	}
	
	/**
	 *   添加
	 *
	 * @param sysCs
	 * @return
	 */
	@AutoLog(value = "测试表-添加")
	@ApiOperation(value="测试表-添加", notes="测试表-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody SysCs sysCs) {
		sysCsService.save(sysCs);
		return Result.OK("添加成功！");
	}
	
	/**
	 *  编辑
	 *
	 * @param sysCs
	 * @return
	 */
	@AutoLog(value = "测试表-编辑")
	@ApiOperation(value="测试表-编辑", notes="测试表-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody SysCs sysCs) {
		sysCsService.updateById(sysCs);
		return Result.OK("编辑成功!");
	}
	
	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "测试表-通过id删除")
	@ApiOperation(value="测试表-通过id删除", notes="测试表-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		sysCsService.removeById(id);
		return Result.OK("删除成功!");
	}
	
	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "测试表-批量删除")
	@ApiOperation(value="测试表-批量删除", notes="测试表-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.sysCsService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}
	
	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "测试表-通过id查询")
	@ApiOperation(value="测试表-通过id查询", notes="测试表-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		SysCs sysCs = sysCsService.getById(id);
		if(sysCs==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(sysCs);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param sysCs
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, SysCs sysCs) {
        return super.exportXls(request, sysCs, SysCs.class, "测试表");
    }

    /**
      * 通过excel导入数据
    *
    * @param request
    * @param response
    * @return
    */
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, SysCs.class);
    }

}
