package com.ruoyi.system.service;

import java.util.List;

import cn.hutool.core.lang.tree.Tree;
import com.ruoyi.common.orm.core.service.IBaseService;
import com.ruoyi.system.domain.SysDept;
import com.ruoyi.system.domain.bo.SysDeptBo;
import com.ruoyi.system.domain.vo.SysDeptVo;

/**
 * 部门管理 服务层
 *
 * @author ruoyi
 */
public interface ISysDeptService extends IBaseService<SysDept>
{
    /**
     * 查询部门管理数据
     *
     * @param dept 部门信息
     * @return 部门信息集合
     */
    List<SysDeptVo> selectDeptList(SysDeptBo dept);

    /**
     * 查询部门树结构信息
     *
     * @param dept 部门信息
     * @return 部门树信息集合
     */
    List<Tree<Long>> selectDeptTreeList(SysDeptBo dept) ;

    /**
     * 构建前端所需要下拉树结构
     *
     * @param depts 部门列表
     * @return 下拉树结构列表
     */
    List<Tree<Long>> buildDeptTreeSelect(List<SysDeptVo> depts);

    /**
     * 根据角色ID查询部门树信息
     *
     * @param roleId 角色ID
     * @return 选中部门列表
     */
    List<Long> selectDeptListByRoleId(Long roleId);

    /**
     * 根据部门ID查询信息
     *
     * @param deptId 部门ID
     * @return 部门信息
     */
    SysDeptVo selectDeptById(Long deptId);

    /**
     * 通过部门ID串查询部门
     *
     * @param deptIds 部门id串
     * @return 部门列表信息
     */
    List<SysDeptVo> selectDeptByIds(List<Long> deptIds);

    /**
     * 根据 部门名称 查询记录数量
     * @param deptName 部门名称
     * @return 记录数量
     */
    long selectDeptCountByName(String deptName);

    /**
     * 根据 部门名称 查询部门信息
     * @param deptName 部门名称
     * @return 部门信息
     */
    SysDeptVo selectDeptByName(String deptName);

    /**
     * 根据ID查询所有子部门（正常状态）
     *
     * @param deptId 部门ID
     * @return 子部门数
     */
    int selectNormalChildrenDeptById(Long deptId);

    /**
     * 是否存在部门子节点
     *
     * @param deptId 部门ID
     * @return 结果
     */
    boolean hasChildByDeptId(Long deptId);

    /**
     * 校验部门名称是否唯一
     *
     * @param dept 部门信息
     * @return 结果
     */
    boolean checkDeptNameUnique(SysDeptBo dept);

    /**
     * 校验部门是否有数据权限
     *
     * @param deptId 部门id
     */
    void checkDeptDataScope(Long deptId);

    /**
     * 新增保存部门信息
     *
     * @param deptBo 部门信息
     * @return true 操作成功，false 操作失败
     */
    boolean insertDept(SysDeptBo deptBo);

    /**
     * 修改保存部门信息
     *
     * @param dept 部门信息
     * @return 结果
     */
    boolean updateDept(SysDeptBo dept);

    /**
     * 删除部门管理信息
     *
     * @param deptId 部门ID
     * @return 结果
     */
    boolean deleteDeptById(Long deptId);

    // TODO Story 1.3: 递归查询部门相关方法 - 当前已注释，需要时取消注释启用
    // 这些方法用于数据权限过滤，获取当前用户可见的部门ID列表
    /*
    /**
     * 递归获取所有子部门ID
     * <p>用于数据权限过滤，获取指定部门及其所有下属部门的ID列表</p>
     * <p>实现方式：基于ancestors字段一次性查询，避免递归查询性能问题</p>
     *
     * @param deptId 父部门ID
     * @return 部门ID列表（包含自己和所有子部门）
     * @example
     * 输入: deptId=1 (生产部)
     * 输出: [1, 2, 3] (生产部、车间A、车间B)
     */
    // List<Long> getSubDepartmentIds(Long deptId);

    /**
     * 获取当前用户可见部门ID列表
     * <p>用于数据权限过滤，根据当前登录用户的角色和部门返回可见的部门ID列表</p>
     * <p>规则：</p>
     * <ul>
     *   <li>超级管理员：返回空列表（表示不过滤，查看所有部门）</li>
     *   <li>部门管理员：返回当前部门 + 所有子部门的ID列表</li>
     * </ul>
     *
     * @return 部门ID列表（超级管理员返回空表示查看全部）
     * @example
     * 超级管理员: []
     * 部门管理员(生产部): [1, 2, 3]
     */
    // List<Long> getCurrentUserDeptIds();
}
