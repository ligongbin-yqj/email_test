package org.jeecg.modules.demo.feishu.categoryLabel.controller;

import java.util.Arrays;
import javax.servlet.http.HttpServletRequest;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import org.jeecg.common.api.vo.Result;
import org.jeecg.modules.demo.feishu.categoryLabel.entity.CategoryLabel;
import org.jeecg.modules.demo.feishu.categoryLabel.service.ICategoryLabelService;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;

import org.jeecg.common.system.base.controller.JeecgController;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.jeecg.common.aspect.annotation.AutoLog;

 /**
 * @Description: 标签类目表
 * @Author: jeecg-boot
 * @Date:   2025-06-23
 * @Version: V1.0
 */
@Api(tags="标签类目表")
@RestController
@RequestMapping("/categoryLabelNew/categoryLabel")
@Slf4j
public class CategoryLabelController extends JeecgController<CategoryLabel, ICategoryLabelService> {
	@Autowired
	private ICategoryLabelService categoryLabelService;

	
	/**
	 * 分页列表查询
	 *
	 * @param categoryLabel
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "标签类目表-分页列表查询")
	@ApiOperation(value="标签类目表-分页列表查询", notes="标签类目表-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(CategoryLabel categoryLabel,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		LambdaQueryWrapper<CategoryLabel> queryWrapper = Wrappers.<CategoryLabel>lambdaQuery()
				.orderByAsc(CategoryLabel::getSortNum);
		Page<CategoryLabel> page = new Page<CategoryLabel>(pageNo, pageSize);
		IPage<CategoryLabel> pageList = categoryLabelService.page(page, queryWrapper);
		pageList.getRecords().forEach(item -> {
			item.setAsycStatus("0".equals(item.getAsycStatus())?"未同步" : "已同步");
		});
		return Result.OK(pageList);
	}

	 /**
	  * 从飞书文档同步
	  */
	 @RequestMapping("/asycToFeishu")
	 public Result<?> asyc() {
		return categoryLabelService.getResultMaps();
	 }

	 /**
	  * 从数据库同步
	  */
	 /*@RequestMapping("/asycToTable")
	 public Result<?> asycToTable() {
		 return categoryLabelService.asycToTable();
	 }*/
	/**
	 *  编辑
	 *
	 * @param categoryLabel
	 * @return
	 */
	@AutoLog(value = "标签类目表-编辑")
	@ApiOperation(value="标签类目表-编辑", notes="标签类目表-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody CategoryLabel categoryLabel) {
		categoryLabelService.updateAsyc(categoryLabel);
		return Result.OK("编辑成功!");
	}
	
	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "标签类目表-通过id删除")
	@ApiOperation(value="标签类目表-通过id删除", notes="标签类目表-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		categoryLabelService.removeById(id);
		return Result.OK("删除成功!");
	}
	
	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "标签类目表-批量删除")
	@ApiOperation(value="标签类目表-批量删除", notes="标签类目表-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.categoryLabelService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}
	
	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "标签类目表-通过id查询")
	@ApiOperation(value="标签类目表-通过id查询", notes="标签类目表-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		CategoryLabel categoryLabel = categoryLabelService.getById(id);
		if(categoryLabel==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(categoryLabel);
	}

	 /**
	  * 通过id查询
	  *
	  * @param
	  * @return
	  */
	 @AutoLog(value = "类目场景表-通过id查询")
	 @ApiOperation(value="类目场景表-通过id查询", notes="类目场景表-通过id查询")
	 @GetMapping(value = "/queryByLabel")
	 public Result<?> queryByLabel(@RequestParam(name="label",required=true) String label) {
		 return categoryLabelService.queryByLabel(label);
	 }

}
