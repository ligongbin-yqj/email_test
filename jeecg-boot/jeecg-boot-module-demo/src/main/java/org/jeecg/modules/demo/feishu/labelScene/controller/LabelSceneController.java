package org.jeecg.modules.demo.feishu.labelScene.controller;

import java.util.Arrays;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.modules.demo.feishu.labelScene.entity.LabelScene;
import org.jeecg.modules.demo.feishu.labelScene.service.ILabelSceneService;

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
 * @Description: 类目场景表
 * @Author: jeecg-boot
 * @Date:   2025-06-24
 * @Version: V1.0
 */
@Api(tags="类目场景表")
@RestController
@RequestMapping("/labelScene/labelScene")
@Slf4j
public class LabelSceneController extends JeecgController<LabelScene, ILabelSceneService> {
	@Autowired
	private ILabelSceneService labelSceneService;
	
	/**
	 * 分页列表查询
	 *
	 * @param labelScene
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	@AutoLog(value = "类目场景表-分页列表查询")
	@ApiOperation(value="类目场景表-分页列表查询", notes="类目场景表-分页列表查询")
	@GetMapping(value = "/list")
	public Result<?> queryPageList(LabelScene labelScene,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<LabelScene> queryWrapper = QueryGenerator.initQueryWrapper(labelScene, req.getParameterMap());
		Page<LabelScene> page = new Page<LabelScene>(pageNo, pageSize);
		IPage<LabelScene> pageList = labelSceneService.page(page, queryWrapper);
		return Result.OK(pageList);
	}
	
	/**
	 *   添加
	 *
	 * @param labelScene
	 * @return
	 */
	@AutoLog(value = "类目场景表-添加")
	@ApiOperation(value="类目场景表-添加", notes="类目场景表-添加")
	@PostMapping(value = "/add")
	public Result<?> add(@RequestBody LabelScene labelScene) {
		labelSceneService.save(labelScene);
		return Result.OK("添加成功！");
	}
	
	/**
	 *  编辑
	 *
	 * @param labelScene
	 * @return
	 */
	@AutoLog(value = "类目场景表-编辑")
	@ApiOperation(value="类目场景表-编辑", notes="类目场景表-编辑")
	@PutMapping(value = "/edit")
	public Result<?> edit(@RequestBody LabelScene labelScene) {
		labelSceneService.updateById(labelScene);
		return Result.OK("编辑成功!");
	}
	
	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "类目场景表-通过id删除")
	@ApiOperation(value="类目场景表-通过id删除", notes="类目场景表-通过id删除")
	@DeleteMapping(value = "/delete")
	public Result<?> delete(@RequestParam(name="id",required=true) String id) {
		labelSceneService.removeById(id);
		return Result.OK("删除成功!");
	}
	
	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "类目场景表-批量删除")
	@ApiOperation(value="类目场景表-批量删除", notes="类目场景表-批量删除")
	@DeleteMapping(value = "/deleteBatch")
	public Result<?> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.labelSceneService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}
	
	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "类目场景表-通过id查询")
	@ApiOperation(value="类目场景表-通过id查询", notes="类目场景表-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<?> queryById(@RequestParam(name="id",required=true) String id) {
		LabelScene labelScene = labelSceneService.getById(id);
		if(labelScene==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(labelScene);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param labelScene
    */
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, LabelScene labelScene) {
        return super.exportXls(request, labelScene, LabelScene.class, "类目场景表");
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
        return super.importExcel(request, response, LabelScene.class);
    }

}
