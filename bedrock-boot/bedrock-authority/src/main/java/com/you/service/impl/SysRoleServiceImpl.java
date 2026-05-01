package com.you.service.impl;

import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.you.common.ResultBean;
import com.you.entity.SysMenu;
import com.you.entity.SysRole;
import com.you.entity.SysRoleMenu;
import com.you.mapper.SysMenuMapper;
import com.you.mapper.SysRoleMapper;
import com.you.service.AuthorityService;
import com.you.service.SysRoleService;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 角色服务实现类
 * @author yyf
 * @version 1.0
 * @date 2023/2/9
 */
@Service
public class SysRoleServiceImpl extends ServiceImpl<SysRoleMapper, SysRole> implements SysRoleService {

    @Resource
    private SysRoleMapper sysRoleMapper;
    @Resource
    private SysMenuMapper sysMenuMapper;
    @Resource
    private AuthorityService authorityService;

    /**
     * 分页获取角色列表
     * @param current
     * @param size
     * @return
     */
    @Override
    public ResultBean listPage(String keyword, Integer current, Integer size) {

        // 创建条件构造器
        QueryWrapper queryWrapper = new QueryWrapper();
        // 按创建时间升序排列
        queryWrapper.orderByAsc("created_time");

        // 解析查询条件
        JSONObject jsonObject = JSONObject.parseObject(keyword);
        if(jsonObject.size() > 0){
            String name = jsonObject.getString("name");
            // 添加名称模糊查询条件
            queryWrapper.like(StrUtil.isNotBlank(name), "name", name);
        }

        // 创建分页对象
        Page<SysRole> page= new Page(current,size);

        // 执行分页查询
        Page<SysRole> pageData = sysRoleMapper.selectPage(page, queryWrapper);

        return ResultBean.success(pageData);
    }

    /**
     * 保存角色
     * @param sysRole
     * @return
     */
    @Override
    public ResultBean saveRole(SysRole sysRole) {
        // 生成唯一ID
        String roleId = UUID.randomUUID().toString().replaceAll("-","");
        sysRole.setId(roleId);

        // 设置创建时间
        sysRole.setCreatedTime(new Date());

        // 保存角色
        save(sysRole);

        return ResultBean.success(sysRole);
    }

    /**
     * 根据id获取角色
     * @param id
     * @return
     */
    @Override
    public ResultBean getInfoById(String id) {

        // 查询角色基本信息
        SysRole sysRole = getById(id);

        // 查询该角色拥有的菜单权限
        List<SysMenu> sysMenuList = sysMenuMapper.getMenuByRoleId(id);
        if(CollectionUtils.isNotEmpty(sysMenuList)){
            // 提取菜单ID列表
            List<String> menuIds = sysMenuList.stream().map(m -> m.getId()).collect(Collectors.toList());

            // 设置到角色对象中
            sysRole.setMenuIds(menuIds);
        }

        return ResultBean.success(sysRole);
    }

    /**
     * 更新角色
     * @param sysRole
     * @return
     */
    @Override
    public ResultBean updateRole(SysRole sysRole) {
        // 设置更新时间
        sysRole.setUpdatedTime(new Date());

        // 更新角色
        updateById(sysRole);

        // 清除所有与该角色相关的权限缓存
        authorityService.clearUserAuthorityInfoByRoleId(sysRole.getId());

        return ResultBean.success(sysRole);
    }

    /**
     * 删除角色
     * @param ids
     * @return
     */
    @Override
    public ResultBean delete(String[] ids) {
        List<String> idList = Arrays.asList(ids);

        // 清除所有与该角色相关的权限缓存
        idList.stream().forEach(id -> {
            authorityService.clearUserAuthorityInfoByRoleId(id);
        });

        // 删除角色
        removeByIds(idList);

        // 删除角色菜单关系
        sysRoleMapper.deleteRoleMenuByRoleId(idList);

        // 删除角色用户关系
        sysRoleMapper.deleteUserRoleByRoleId(idList);

        return ResultBean.success();
    }

    /**
     * 分配权限
     * @param id
     * @param menuIds
     * @return
     */
    @Override
    public ResultBean perm(String id, String[] menuIds) {

        // 组装前端勾选的角色权限信息
        List<SysRoleMenu> roleMenuList = new ArrayList<>();
        Arrays.stream(menuIds).forEach(menuId -> {
            SysRoleMenu sysRoleMenu = new SysRoleMenu();
            sysRoleMenu.setRoleId(id);
            sysRoleMenu.setMenuId(menuId);
            roleMenuList.add(sysRoleMenu);
        });

        // 删除原来的角色权限关系
        sysRoleMapper.deleteRoleMenuByRoleId(Arrays.asList(id));

        // 保存现在的角色权限关系
        if(CollectionUtils.isNotEmpty(roleMenuList)){
            sysRoleMapper.batchSaveRoleMenu(roleMenuList);
        }

        // 清除所有与该角色相关的权限缓存
        authorityService.clearUserAuthorityInfoByRoleId(id);

        return ResultBean.success(menuIds);
    }

}
