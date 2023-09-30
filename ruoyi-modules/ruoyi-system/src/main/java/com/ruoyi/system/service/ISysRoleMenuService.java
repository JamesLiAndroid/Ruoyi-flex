package com.ruoyi.system.service;

import com.ruoyi.common.orm.core.service.IBaseService;
import com.ruoyi.system.domain.SysRoleMenu;

/**
 * ruoyi-flex
 *
 * @author dataprince数据小王子
 */
public interface ISysRoleMenuService extends IBaseService<SysRoleMenu> {

     /**
     * 批量删除角色菜单关联信息
     *
     * @param ids 需要删除的数据ID
     * @return true 删除成功，false 删除失败。
     */
    boolean deleteRoleMenu(Long[] ids);

}
