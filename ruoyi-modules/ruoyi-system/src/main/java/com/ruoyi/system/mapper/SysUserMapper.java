package com.ruoyi.system.mapper;

import java.util.List;

import com.mybatisflex.core.BaseMapper;
import com.ruoyi.system.domain.SysUser;
import com.ruoyi.system.domain.vo.SysUserVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 用户表 数据层
 *
 * @author ruoyi
 */
@Mapper
public interface SysUserMapper extends BaseMapper<SysUser>
{
//    /**
//     * 根据条件分页查询用户列表
//     *
//     * @param sysUser 用户信息
//     * @return 用户信息集合信息
//     */
//    List<SysUser> selectUserList(SysUser sysUser);

//    /**
//     * 根据条件分页查询已配用户角色列表
//     *
//     * @param user 用户信息
//     * @return 用户信息集合信息
//     */
//    List<SysUser> selectAllocatedList(SysUser user);
//
//    /**
//     * 根据条件分页查询未分配用户角色列表
//     *
//     * @param user 用户信息
//     * @return 用户信息集合信息
//     */
//    List<SysUser> selectUnallocatedList(SysUser user);
}
