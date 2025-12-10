package org.jeecg.modules.demo.feishu.labelBusiness.controller;

import java.util.Arrays;
import java.util.List;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.modules.demo.feishu.categoryLabel.entity.CategoryLabel;
import org.jeecg.modules.demo.feishu.categoryLabel.service.ICategoryLabelService;
import org.jeecg.modules.demo.feishu.labelBusiness.entity.LabelBusiness;
import org.jeecg.modules.demo.feishu.labelBusiness.service.ILabelBusinessService;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;

import org.jeecg.common.system.base.controller.JeecgController;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.jeecg.common.aspect.annotation.AutoLog;

 /**
 * @Description: 标签业务表
 * @Author: jeecg-boot
 * @Date:   2025-06-27
 * @Version: V1.0
 */
@Api(tags="标签业务表")
@RestController
@RequestMapping("/labelBusiness/labelBusiness")
@Slf4j
public class LabelBusinessController extends JeecgController<LabelBusiness, ILabelBusinessService> {
	@Autowired
	private ILabelBusinessService labelBusinessService;
	@Autowired
	private ICategoryLabelService categoryLabelService;
	
	/**
	 * 分页列表查询
	 *
	 * @param labelBusiness
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "标签业务表-分页列表查询")
	@ApiOperation(value="标签业务表-分页列表查询", notes="标签业务表-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(LabelBusiness labelBusiness,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<LabelBusiness> queryWrapper = QueryGenerator.initQueryWrapper(labelBusiness, req.getParameterMap());
		Page<LabelBusiness> page = new Page<LabelBusiness>(pageNo, pageSize);
		IPage<LabelBusiness> pageList = labelBusinessService.page(page, queryWrapper);
		return Result.OK(pageList);
	}
	
	/**
	 *   添加
	 *
	 * @param labelBusiness
	 * @return
	 */
	@AutoLog(value = "标签业务表-添加")
	@ApiOperation(value="标签业务表-添加", notes="标签业务表-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody LabelBusiness labelBusiness) {
		List<CategoryLabel> list = categoryLabelService.list(
				Wrappers.<CategoryLabel>lambdaQuery()
						.eq(CategoryLabel::getLablel, labelBusiness.getLabelName())
		);
		labelBusiness.setLabelId(list.get(0).getId());
		labelBusinessService.save(labelBusiness);
		return Result.OK("添加成功！");
	}
	
	/**
	 *  编辑
	 *
	 * @param labelBusiness
	 * @return
	 */
	@AutoLog(value = "标签业务表-编辑")
	@ApiOperation(value="标签业务表-编辑", notes="标签业务表-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody LabelBusiness labelBusiness) {
		labelBusinessService.updateById(labelBusiness);
		return Result.OK("编辑成功!");
	}
	
	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "标签业务表-通过id删除")
	@ApiOperation(value="标签业务表-通过id删除", notes="标签业务表-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		labelBusinessService.removeById(id);
		return Result.OK("删除成功!");
	}
	
	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "标签业务表-批量删除")
	@ApiOperation(value="标签业务表-批量删除", notes="标签业务表-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.labelBusinessService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}
	
	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "标签业务表-通过id查询")
	@ApiOperation(value="标签业务表-通过id查询", notes="标签业务表-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		LabelBusiness labelBusiness = labelBusinessService.getById(id);
		if(labelBusiness==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(labelBusiness);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param labelBusiness
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, LabelBusiness labelBusiness) {
        return super.exportXls(request, labelBusiness, LabelBusiness.class, "标签业务表");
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
        return super.importExcel(request, response, LabelBusiness.class);
    }

}
