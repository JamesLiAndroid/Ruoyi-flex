package com.ruoyi.system.service.impl;

import com.mybatisflex.core.query.QueryWrapper;
import com.ruoyi.common.orm.core.service.impl.BaseServiceImpl;
import com.ruoyi.system.domain.SysRoleMenu;
import com.ruoyi.system.mapper.SysRoleMenuMapper;
import com.ruoyi.system.service.ISysRoleMenuService;
import org.springframework.stereotype.Service;

import java.util.Arrays;

import static com.ruoyi.system.domain.table.SysRoleMenuTableDef.SYS_ROLE_MENU;

/**
 * SysRoleMenu服务实现类
 *
 * @author dataprince数据小王子
 */
@Service
public class SysRoleMenuServiceImpl extends BaseServiceImpl<SysRoleMenuMapper, SysRoleMenu> implements ISysRoleMenuService {

    /**
     * 批量删除角色菜单关联信息
     * delete from sys_role_menu where role_id in
     * @param ids 需要删除的数据ID
     * @return true 删除成功，false 删除失败。
     */
    @Override
    public boolean deleteRoleMenu(Long[] ids) {
        QueryWrapper queryWrapper = QueryWrapper.create().from(SYS_ROLE_MENU).where(SYS_ROLE_MENU.ROLE_ID.in(Arrays.asList(ids)));
        return this.remove(queryWrapper);
    }
}
