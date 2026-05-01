package com.you.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.you.entity.SysMenu;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 菜单 Mapper 接口
 * @author yyf
 * @version 1.0
 * @date 2023/2/9
 */
@Mapper
public interface SysMenuMapper extends BaseMapper<SysMenu> {

    // 根据用户id获取菜单权限
    List<SysMenu> getMenuByUserId(String userId);

    // 根据角色id获取菜单权限
    List<SysMenu> getMenuByRoleId(String roleId);

    // 根据菜单id删除角色菜单关系
    void deleteRoleMenuByMenuId(String menuId);
}
