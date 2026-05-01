package com.you.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.you.entity.SysRole;
import com.you.entity.SysRoleMenu;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 角色 Mapper 接口
 * @author yyf
 * @version 1.0
 * @date 2023/2/9
 */
@Mapper
public interface SysRoleMapper extends BaseMapper<SysRole> {

    // 根据用户id获取角色信息
    List<SysRole> getRoleInfoByUserId(String userId);

    // 根据角色id删除角色菜单关系
    void deleteRoleMenuByRoleId(@Param("roleIds") List roleIds);

    // 根据角色id删除用户角色关系
    void deleteUserRoleByRoleId(@Param("roleIds") List roleIds);

    // 批量新增角色菜单关系
    void batchSaveRoleMenu(List<SysRoleMenu> roleMenuList);
}
