package com.you.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.you.entity.SysUser;
import com.you.entity.SysUserRole;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 用户Mapper接口
 * @author yyf
 * @version 1.0
 * @date 2023/2/6
 */
@Mapper
public interface SysUserMapper extends BaseMapper<SysUser> {

    // 根据角色id获取用户信息
    List<SysUser> getUserInfoByRoleId(String roleId);

    // 根据菜单id获取用户信息
    List<SysUser> getUserInfoByMenuId(String menuId);

    // 根据用户id删除用户角色关系
    void deleteUserRoleByUserId(@Param("userIds") List userIds);

    // 批量新增用户角色关系
    void batcSaveUserRole(List<SysUserRole> userRoleList);
}
