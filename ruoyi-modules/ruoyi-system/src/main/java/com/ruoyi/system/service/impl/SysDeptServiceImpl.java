package com.ruoyi.system.service.impl;

import java.util.ArrayList;
import java.util.List;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.lang.tree.Tree;
import cn.hutool.core.util.ObjectUtil;
import com.mybatisflex.core.query.QueryMethods;
import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.core.update.UpdateChain;
import com.ruoyi.common.core.constant.CacheNames;
import com.ruoyi.common.core.service.DeptService;
import com.ruoyi.common.core.utils.MapstructUtils;
import com.ruoyi.common.core.utils.TreeBuildUtils;
import com.ruoyi.common.orm.core.service.impl.BaseServiceImpl;
import com.ruoyi.common.security.utils.LoginHelper;
import com.ruoyi.system.domain.*;
import com.ruoyi.system.domain.bo.SysDeptBo;
import com.ruoyi.system.domain.vo.SysDeptVo;
import com.ruoyi.system.domain.vo.SysRoleVo;
import com.ruoyi.system.service.ISysDataScopeService;
import com.ruoyi.system.service.ISysRoleService;
import jakarta.annotation.Resource;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import com.ruoyi.common.core.constant.UserConstants;
import com.ruoyi.common.core.core.text.Convert;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.core.utils.SpringUtils;
import com.ruoyi.system.mapper.SysDeptMapper;
import com.ruoyi.system.service.ISysDeptService;
import org.springframework.transaction.annotation.Transactional;

import static com.mybatisflex.core.query.QueryMethods.select;
import static com.ruoyi.system.domain.table.SysDeptTableDef.SYS_DEPT;
import static com.ruoyi.system.domain.table.SysRoleDeptTableDef.SYS_ROLE_DEPT;

/**
 * 部门管理 服务实现
 *
 * @author ruoyi
 * @author dataprince数据小王子
 */
@RequiredArgsConstructor
@Service
public class SysDeptServiceImpl extends BaseServiceImpl<SysDeptMapper, SysDept> implements ISysDeptService, DeptService {
    @Resource
    private SysDeptMapper deptMapper;
    @Resource
    private ISysRoleService sysRoleService;
    @Resource
    private ISysDataScopeService dataScopeService;

    @Override
    public QueryWrapper query() {
        return super.query().from(SYS_DEPT);
    }

    /**
     * 根据deptBo构建QueryWrapper查询条件
     *
     * @param deptBo
     * @return 查询条件
     */
    private QueryWrapper buildQueryWrapper(SysDeptBo deptBo) {
        QueryWrapper queryWrapper = super.buildBaseQueryWrapper()
            //where(SYS_DEPT.DEL_FLAG.eq(0));//逻辑删除字段，mybatis-flex会自动添加该条件
            .and(SYS_DEPT.DEPT_ID.eq(deptBo.getDeptId()))
            .and(SYS_DEPT.PARENT_ID.eq(deptBo.getParentId()))
            .and(SYS_DEPT.DEPT_NAME.like(deptBo.getDeptName()))
            .and(SYS_DEPT.STATUS.eq(deptBo.getStatus()))
            .orderBy(SYS_DEPT.ANCESTORS.asc(), SYS_DEPT.PARENT_ID.asc(), SYS_DEPT.ORDER_NUM.asc());
        return queryWrapper;
    }

    /**
     * 查询部门管理数据
     *
     * @param deptBo 部门信息
     * @return 部门信息集合
     */
    @Override
    public List<SysDeptVo> selectDeptList(SysDeptBo deptBo) {
        QueryWrapper queryWrapper = dataScopeService.addCondition(buildQueryWrapper(deptBo));//数据权限条件过滤
        return this.listAs(queryWrapper, SysDeptVo.class);
    }

    /**
     * 查询部门树结构信息
     *
     * @param dept 部门信息
     * @return 部门树信息集合
     */
    @Override
    public List<Tree<Long>> selectDeptTreeList(SysDeptBo dept) {
        // 只查询未禁用部门
        dept.setStatus(UserConstants.DEPT_NORMAL);
        List<SysDeptVo> deptLists = SpringUtils.getAopProxy(this).selectDeptList(dept);
        return buildDeptTreeSelect(deptLists);
    }

    /**
     * 构建前端所需要下拉树结构
     *
     * @param deptLists 部门列表
     * @return 下拉树结构列表
     */
    @Override
    public List<Tree<Long>> buildDeptTreeSelect(List<SysDeptVo> deptLists) {
        if (CollUtil.isEmpty(deptLists)) {
            return CollUtil.newArrayList();
        }
        return TreeBuildUtils.build(deptLists, (dept, tree) ->
            tree.setId(dept.getDeptId())
                .setParentId(dept.getParentId())
                .setName(dept.getDeptName())
                .setWeight(dept.getOrderNum()));
    }

    /**
     * 根据角色ID查询部门树信息
     *
     * @param roleId 角色ID
     * @return 选中部门列表
     */
    @Override
    public List<Long> selectDeptListByRoleId(Long roleId) {
        /*select d.dept_id
        from sys_dept d
        left join sys_role_dept rd on d.dept_id = rd.dept_id
        where rd.role_id = #{roleId}
            <if test="deptCheckStrictly">
            and d.dept_id not in (select d.parent_id from sys_dept d inner join sys_role_dept rd on d.dept_id = rd.dept_id and rd.role_id = #{roleId})
            </if>
        order by d.parent_id, d.order_num*/
        SysRoleVo role = sysRoleService.selectRoleById(roleId);

        QueryWrapper queryWrapper = QueryWrapper.create()
            .select(SYS_DEPT.DEPT_ID)
            .from(SYS_DEPT.as("d"))
            .leftJoin(SYS_ROLE_DEPT).as("rd").on(SYS_ROLE_DEPT.DEPT_ID.eq(SYS_DEPT.DEPT_ID))
            .where(SYS_ROLE_DEPT.ROLE_ID.eq(roleId));
        //部门树选择项是否关联显示
        if (ObjectUtil.isNotNull(role.getDeptCheckStrictly()) && role.getDeptCheckStrictly().equals(true)) {
            queryWrapper.and(SYS_DEPT.DEPT_ID.notIn(select(SYS_DEPT.PARENT_ID).from(SYS_DEPT).innerJoin(SYS_ROLE_DEPT).on(SYS_ROLE_DEPT.DEPT_ID.eq(SYS_DEPT.DEPT_ID).and(SYS_ROLE_DEPT.ROLE_ID.eq(roleId)))));
        }
        queryWrapper.orderBy(SYS_DEPT.ANCESTORS.asc(), SYS_DEPT.PARENT_ID.asc(), SYS_DEPT.ORDER_NUM.asc());


        return this.listAs(queryWrapper, Long.class);
    }

    /**
     * 根据部门ID查询信息
     *
     * @param deptId 部门ID
     * @return 部门信息
     */
    @Cacheable(cacheNames = CacheNames.SYS_DEPT, key = "#deptId")
    @Override
    public SysDeptVo selectDeptById(Long deptId) {
        QueryWrapper queryWrapper = query().where(SYS_DEPT.DEPT_ID.eq(deptId));
        return this.getOneAs(queryWrapper, SysDeptVo.class);
    }

    /**
     * 通过部门ID串查询部门
     *
     * @param deptIds 部门id串
     * @return 部门列表信息
     */
    @Override
    public List<SysDeptVo> selectDeptByIds(List<Long> deptIds) {
        QueryWrapper queryWrapper = QueryWrapper.create()
            .select(SYS_DEPT.DEPT_ID, SYS_DEPT.DEPT_NAME, SYS_DEPT.LEADER)
            .from(SYS_DEPT)
            .where(SYS_DEPT.STATUS.eq(UserConstants.DEPT_NORMAL))
            .and(SYS_DEPT.DEPT_ID.in(deptIds));
        return this.listAs(queryWrapper, SysDeptVo.class);
    }

    /**
     * 根据 部门名称 查询记录数量
     *
     * @param deptName 部门名称
     * @return 记录数量
     */
    @Override
    public long selectDeptCountByName(String deptName) {
        QueryWrapper queryWrapper = query().where(SYS_DEPT.DEPT_NAME.eq(deptName)).and(SYS_DEPT.STATUS.eq("0"));
        return this.count(queryWrapper);
    }

    /**
     * 根据 部门名称 查询部门信息
     *
     * @param deptName 部门名称
     * @return 部门信息
     */
    @Override
    public SysDeptVo selectDeptByName(String deptName) {
        QueryWrapper queryWrapper = query().where(SYS_DEPT.DEPT_NAME.eq(deptName)).and(SYS_DEPT.STATUS.eq("0"));
        return this.getOneAs(queryWrapper, SysDeptVo.class);
    }

    /**
     * 根据ID查询所有子部门（正常状态）
     *
     * @param deptId 部门ID
     * @return 子部门数
     */
    @Override
    public int selectNormalChildrenDeptById(Long deptId) {
        QueryWrapper queryWrapper = QueryWrapper.create()
            .select(QueryMethods.count(SYS_DEPT.DEPT_ID))
            .from(SYS_DEPT)
            .where(SYS_DEPT.STATUS.eq("0"))
            .and(QueryMethods.findInSet(QueryMethods.number(deptId), SYS_DEPT.ANCESTORS).gt(0));

        return deptMapper.selectObjectByQueryAs(queryWrapper, Integer.class);
    }

    /**
     * 是否存在子节点
     *
     * @param deptId 部门ID
     * @return 结果
     */
    @Override
    public boolean hasChildByDeptId(Long deptId) {
        QueryWrapper queryWrapper = QueryWrapper.create()
            .select(QueryMethods.count(SYS_DEPT.DEPT_ID))
            .from(SYS_DEPT)
            .and(SYS_DEPT.PARENT_ID.eq(deptId));

        int result = deptMapper.selectObjectByQueryAs(queryWrapper, Integer.class);
        return result > 0;
    }


    /**
     * 校验部门名称是否唯一
     *
     * @param dept 部门信息
     * @return 结果
     */
    @Override
    public boolean checkDeptNameUnique(SysDeptBo dept) {
        Long deptId = ObjectUtil.isNull(dept.getDeptId()) ? -1L : dept.getDeptId();

        QueryWrapper queryWrapper = query().where(SYS_DEPT.DEPT_NAME.eq(dept.getDeptName()));
        queryWrapper.and(SYS_DEPT.PARENT_ID.eq(dept.getParentId()));
        SysDeptVo info = this.getOneAs(queryWrapper, SysDeptVo.class);

        if (StringUtils.isNotNull(info) && info.getDeptId().longValue() != deptId.longValue()) {
            return UserConstants.NOT_UNIQUE;
        }
        return UserConstants.UNIQUE;
    }

    /**
     * 校验部门是否有数据权限
     *
     * @param deptId 部门id
     */
    @Override
    public void checkDeptDataScope(Long deptId) {
        if (ObjectUtil.isNull(deptId)) {
            return;
        }
        if (LoginHelper.isSuperAdmin()) {
            return;
        }

        SysDeptBo dept = new SysDeptBo();
        dept.setDeptId(deptId);
        List<SysDeptVo> deptLists = SpringUtils.getAopProxy(this).selectDeptList(dept);
        if (ObjectUtil.isNull(deptLists)) {
            throw new ServiceException("没有权限访问部门数据！");
        }
    }

    /**
     * 新增保存部门信息
     *
     * @param deptBo 部门信息
     * @return true 操作成功，false 操作失败
     */
    @Override
    public boolean insertDept(SysDeptBo deptBo) {
        SysDeptVo info = selectDeptById(deptBo.getParentId());
        // 如果父节点不为正常状态,则不允许新增子节点
        if (!UserConstants.DEPT_NORMAL.equals(info.getStatus())) {
            throw new ServiceException("部门停用，不允许新增");
        }

        // TODO Story 1.4: 部门层级限制（最多支持3层）- 当前已注释，需要时取消注释启用
        // 检查部门层级是否超过3层（公司 → 部门 → 车间 为3层）
        // ancestors格式示例: "0" (1层), "0,1" (2层), "0,1,2" (3层)
        /*
        String[] ancestorArray = info.getAncestors().split(",");
        if (ancestorArray.length >= 3) { // ancestors长度>=3 意味着当前已有3层，再新增子部门会超过限制
            throw new ServiceException("部门层级超过3层，不允许新增子部门");
        }
        */

        SysDept dept = MapstructUtils.convert(deptBo, SysDept.class);
        dept.setAncestors(info.getAncestors() + "," + dept.getParentId());
        dept.setDelFlag(0);//0 代表存在
        return this.save(dept);
    }

    /**
     * 修改保存部门信息
     *
     * @param deptBo 部门信息
     * @return 结果:true 更新成功，false 更新失败
     */
    @Transactional
    @CacheEvict(cacheNames = CacheNames.SYS_DEPT, key = "#deptBo.deptId")
    @Override
    public boolean updateDept(SysDeptBo deptBo) {
        SysDept dept = MapstructUtils.convert(deptBo, SysDept.class);
        SysDeptVo newParentDept = selectDeptById(dept.getParentId());
        SysDeptVo oldDept = selectDeptById(dept.getDeptId());
        if (StringUtils.isNotNull(newParentDept) && StringUtils.isNotNull(oldDept)) {
            String newAncestors = newParentDept.getAncestors() + "," + newParentDept.getDeptId();
            String oldAncestors = oldDept.getAncestors();
            dept.setAncestors(newAncestors);
            updateDeptChildren(dept.getDeptId(), newAncestors, oldAncestors);
        }
        boolean result = this.updateById(dept);
        if (UserConstants.DEPT_NORMAL.equals(dept.getStatus()) && StringUtils.isNotEmpty(dept.getAncestors())
            && !StringUtils.equals("0", dept.getAncestors())) {
            // 如果该部门是启用状态，则启用该部门的所有上级部门
            updateParentDeptStatusNormal(dept);
        }
        return result;
    }

    /**
     * 修改该部门的父级部门状态
     *
     * @param dept 当前部门
     */
    private void updateParentDeptStatusNormal(SysDept dept) {
        String ancestors = dept.getAncestors();
        Long[] deptIds = Convert.toLongArray(ancestors);

        UpdateChain.of(SysDept.class)
            .set(SysDept::getStatus, "0")
            .where(SysDept::getDeptId).in(deptIds)
            .update();
    }

    /**
     * 修改子元素关系
     *
     * @param deptId       被修改的部门ID
     * @param newAncestors 新的父ID集合
     * @param oldAncestors 旧的父ID集合
     */
    @Transactional
    public void updateDeptChildren(Long deptId, String newAncestors, String oldAncestors) {
        //select * from sys_dept where find_in_set(#{deptId}, ancestors)
        QueryWrapper queryWrapper = QueryWrapper.create()
            .from(SYS_DEPT)
            .where(QueryMethods.findInSet(QueryMethods.number(deptId), SYS_DEPT.ANCESTORS).gt(0));

        List<SysDeptVo> children = this.listAs(queryWrapper, SysDeptVo.class);

        for (SysDeptVo child : children) {
            child.setAncestors(child.getAncestors().replaceFirst(oldAncestors, newAncestors));

            UpdateChain.of(SysDept.class)
                .set(SysDept::getAncestors, child.getAncestors())
                .where(SysDept::getDeptId).eq(child.getDeptId())
                .update();
        }
    }

    /**
     * 删除部门管理信息
     *
     * @param deptId 部门ID
     * @return 结果
     */
    @Override
    public boolean deleteDeptById(Long deptId) {
        return this.removeById(deptId);
    }

    /**
     * 通过部门ID查询部门名称
     *
     * @param deptIds 部门ID串逗号分隔
     * @return 部门名称串逗号分隔
     */
    @Override
    public String selectDeptNameByIds(String deptIds) {
        List<String> list = new ArrayList<>();
        for (Long id : StringUtils.splitTo(deptIds, Convert::toLong)) {
            SysDeptVo dept = SpringUtils.getAopProxy(this).selectDeptById(id);
            if (ObjectUtil.isNotNull(dept)) {
                list.add(dept.getDeptName());
            }
        }
        return String.join(StringUtils.SEPARATOR, list);
    }

    // TODO Story 1.3: 递归查询部门相关方法实现 - 当前已注释，需要时取消注释启用
    // 这些方法用于数据权限过滤，获取当前用户可见的部门ID列表
    // 注意：需要同时取消注释ISysDeptService接口中的方法声明
    /*
    /**
     * 递归获取所有子部门ID
     * <p>基于ancestors字段一次性查询，性能优于递归查询</p>
     *
     * @param deptId 父部门ID
     * @return 部门ID列表（包含自己和所有子部门）
     */
    /*
    @Override
    public List<Long> getSubDepartmentIds(Long deptId) {
        List<Long> deptIds = new ArrayList<>();
        deptIds.add(deptId);

        // 使用ancestors字段一次性查询所有子部门（性能优化）
        // SQL: SELECT dept_id FROM sys_dept WHERE find_in_set(#{deptId}, ancestors) > 0
        QueryWrapper queryWrapper = QueryWrapper.create()
            .select(SYS_DEPT.DEPT_ID)
            .from(SYS_DEPT)
            .where(QueryMethods.findInSet(
                QueryMethods.number(deptId),
                SYS_DEPT.ANCESTORS
            ).gt(0));

        List<Long> childIds = this.listAs(queryWrapper, Long.class);
        deptIds.addAll(childIds);

        return deptIds;
    }

    /**
     * 获取当前用户可见部门ID列表
     * <p>根据用户角色返回可见部门：超级管理员返回空（查看全部），部门管理员返回本部门+子部门</p>
     *
     * @return 部门ID列表（超级管理员返回空表示查看全部）
     */
    /*
    @Override
    public List<Long> getCurrentUserDeptIds() {
        // 获取当前登录用户
        LoginUser loginUser = LoginHelper.getLoginUser();
        if (ObjectUtil.isNull(loginUser)) {
            return Collections.emptyList();
        }

        // 超级管理员返回空列表（表示不过滤，查看所有部门）
        if (LoginHelper.isSuperAdmin()) {
            return Collections.emptyList();
        }

        // 获取当前用户的部门ID
        Long deptId = loginUser.getDeptId();
        if (ObjectUtil.isNull(deptId)) {
            return Collections.emptyList();
        }

        // 返回当前部门 + 所有子部门
        return getSubDepartmentIds(deptId);
    }
    */
}
