package com.ruoyi.demo.controller;

import java.util.List;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.demo.domain.DemoCustomer;
import com.ruoyi.demo.service.IDemoCustomerService;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.common.core.page.TableDataInfo;

/**
 * 客户主表(mb)Controller
 * 
 * @author 数据小王子
 * @date 2023-07-11
 */
@RestController
@RequestMapping("/demo/customer")
public class DemoCustomerController extends BaseController
{
    @Autowired
    private IDemoCustomerService demoCustomerService;

    /**
     * 查询客户主表(mb)列表
     */
    @PreAuthorize("@ss.hasPermi('demo:customer:list')")
    @GetMapping("/list")
    public TableDataInfo list(DemoCustomer demoCustomer)
    {
        startPage();
        List<DemoCustomer> list = demoCustomerService.selectDemoCustomerList(demoCustomer);
        return getDataTable(list);
    }

    /**
     * 导出客户主表(mb)列表
     */
    @PreAuthorize("@ss.hasPermi('demo:customer:export')")
    @Log(title = "客户主表(mb)", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, DemoCustomer demoCustomer)
    {
        List<DemoCustomer> list = demoCustomerService.selectDemoCustomerList(demoCustomer);
        ExcelUtil<DemoCustomer> util = new ExcelUtil<DemoCustomer>(DemoCustomer.class);
        util.exportExcel(response, list, "客户主表(mb)数据");
    }

    /**
     * 获取客户主表(mb)详细信息
     */
    @PreAuthorize("@ss.hasPermi('demo:customer:query')")
    @GetMapping(value = "/{customerId}")
    public AjaxResult getInfo(@PathVariable("customerId") Long customerId)
    {
        return success(demoCustomerService.selectDemoCustomerByCustomerId(customerId));
    }

    /**
     * 新增客户主表(mb)
     */
    @PreAuthorize("@ss.hasPermi('demo:customer:add')")
    @Log(title = "客户主表(mb)", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody DemoCustomer demoCustomer)
    {
        return toAjax(demoCustomerService.insertDemoCustomer(demoCustomer));
    }

    /**
     * 修改客户主表(mb)
     */
    @PreAuthorize("@ss.hasPermi('demo:customer:edit')")
    @Log(title = "客户主表(mb)", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody DemoCustomer demoCustomer)
    {
        return toAjax(demoCustomerService.updateDemoCustomer(demoCustomer));
    }

    /**
     * 删除客户主表(mb)
     */
    @PreAuthorize("@ss.hasPermi('demo:customer:remove')")
    @Log(title = "客户主表(mb)", businessType = BusinessType.DELETE)
	@DeleteMapping("/{customerIds}")
    public AjaxResult remove(@PathVariable Long[] customerIds)
    {
        return toAjax(demoCustomerService.deleteDemoCustomerByCustomerIds(customerIds));
    }
}
