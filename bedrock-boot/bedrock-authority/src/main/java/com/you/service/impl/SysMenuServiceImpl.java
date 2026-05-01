package com.you.service.impl;

import cn.hutool.core.map.MapUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.you.common.ResultBean;
import com.you.dto.SysMenuDto;
import com.you.entity.SysMenu;
import com.you.entity.SysUser;
import com.you.mapper.SysMenuMapper;
import com.you.service.AuthorityService;
import com.you.service.SysMenuService;
import com.you.service.SysUserService;
import io.netty.util.internal.StringUtil;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import java.security.Principal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;

/**
 * 菜单服务实现类
 * @author yyf
 * @version 1.0
 * @date 2023/2/9
 */
@Service
public class SysMenuServiceImpl extends ServiceImpl<SysMenuMapper, SysMenu> implements SysMenuService {

    @Resource
    private SysUserService sysUserService;
    @Resource
    private AuthorityService authorityService;
    @Resource
    private SysMenuMapper sysMenuMapper;

    /**
     * 获取当前用户的导航菜单和权限信息
     * @param principal
     * @return
     */
    @Override
    public ResultBean nav(Principal principal) {
        // 根据用户名获取用户信息
        SysUser sysUser = sysUserService.getByUsername(principal.getName());

        // 获取用户的权限信息（角色 + 菜单权限）
        String authorityInfo = authorityService.getUserAuthorityInfo(sysUser.getId());

        // 将权限字符串转换为数组（用逗号分隔）
        String[] authorityInfoArray = StringUtils.tokenizeToStringArray(authorityInfo, ",");

        // 获取用户的菜单列表
        List<SysMenu> sysMenuList = sysMenuMapper.getMenuByUserId(sysUser.getId());

        // 将菜单列表转换为树形结构（层级关系）
        List<SysMenu> menuTree= buildMenuTree(sysMenuList);

        return ResultBean.success(MapUtil.builder().put("menuList",convert(menuTree)).put("permList", authorityInfoArray).map());
    }

    /**
     * 分页获取一级菜单列表
     * @param current
     * @param size
     * @return
     */
    @Override
    public ResultBean listPage(Integer current, Integer size) {

        // 构建查询条件：parent_id = 0（一级菜单）
        QueryWrapper queryWrapper = new QueryWrapper();
        queryWrapper.eq("parent_id",0L);
        queryWrapper.orderByAsc("order_num");

        // 执行分页查询
        Page<SysMenu> page= new Page(current,size);
        Page<SysMenu> pageData = sysMenuMapper.selectPage(page, queryWrapper);

        // 遍历每个一级菜单，判断是否有子菜单
        pageData.getRecords().forEach(sysMenu -> {
            // 判断是否存在子菜单
            Boolean hasChildren = hasChildren(sysMenu.getId());
            // 设置是否有子菜单的标志
            sysMenu.setHasChildren(hasChildren);
        });

        return ResultBean.success(pageData);
    }

    /**
     * 获取指定菜单的子菜单列表
     * @param id
     * @return
     */
    @Override
    public ResultBean getChildrenList(String id) {

        // 构建查询条件：parent_id = 传入的id
        QueryWrapper queryWrapper = new QueryWrapper();
        queryWrapper.eq("parent_id",id);
        queryWrapper.orderByAsc("order_num");
        List<SysMenu> list = sysMenuMapper.selectList(queryWrapper);

        // 判断每个子菜单是否还有下级菜单
        list.forEach(sysMenu -> {
            // 判断是否存在子菜单
            Boolean hasChildren = hasChildren(sysMenu.getId());
            // 设置是否有子菜单的标志
            sysMenu.setHasChildren(hasChildren);
        });
        return ResultBean.success(list);
    }

    /**
     * 获取完整的菜单树（所有菜单）
     * @return
     */
    @Override
    public List<SysMenu> treeList() {
        // 获取所有菜单
        List<SysMenu> allList = list();
        // 找出所有根节点（parent_id = "0"）
        List<SysMenu> root = new ArrayList<SysMenu>();
        for (SysMenu nav : allList) {
            if (nav.getParentId().equals("0")){     //父节点是0的，为根节点。
                root.add(nav);
            }
        }

        // 为每个根节点设置子菜单（递归调用）
        for (SysMenu nav : root) {
            List<SysMenu> childList = getChild(nav.getId(), allList);
            nav.setChildren(childList);
        }

        return  root;
    }

    /**
     * 递归获取子节点
     * @param id 父节点id
     * @param allList 所有列表
     * @return 每个根节点下，所有子菜单列表
     */
    public List<SysMenu> getChild(String id,List<SysMenu> allList){
        // 找出所有直接子节点
        List<SysMenu> childList = new ArrayList<SysMenu>();
        for (SysMenu nav : allList) {
            // 遍历所有节点，将所有菜单的父id与传过来的根节点的id比较
            if (nav.getParentId().equals(id)){
                childList.add(nav);
            }
        }

        // 递归为每个子节点查找其子节点
        for (SysMenu nav : childList) {
            nav.setChildren(getChild(nav.getId(), allList));
        }

        // 如果没有子节点，返回空列表（递归终止条件）
        if (childList.size() == 0 ){
            return new ArrayList<SysMenu>();
        }

        return childList;
    }

    /**
     * 保存菜单
     * @param sysMenu
     * @return
     */
    @Override
    public ResultBean saveMenu(SysMenu sysMenu) {
        // 生成唯一ID
        String menuId = UUID.randomUUID().toString().replaceAll("-","");
        sysMenu.setId(menuId);

        // 未选择上级菜单，则默认为根菜单（parent_id = "0"）
        if(StringUtil.isNullOrEmpty(sysMenu.getParentId())){
            sysMenu.setParentId("0");
        }

        // 设置创建时间
        sysMenu.setCreatedTime(new Date());

        // 保存菜单
        save(sysMenu);

        return ResultBean.success(sysMenu);
    }

    /**
     * 更新菜单
     * @param sysMenu
     * @return
     */
    @Override
    public ResultBean updateMenu(SysMenu sysMenu) {
        // 设置更新时间
        sysMenu.setUpdatedTime(new Date());

        // 未选择上级菜单，则默认为根菜单（parent_id = "0"）
        if(StringUtil.isNullOrEmpty(sysMenu.getParentId())){
            sysMenu.setParentId("0");
        }

        // 更新菜单
        updateById(sysMenu);

        // 清除所有与该菜单相关的权限缓存
        authorityService.clearUserAuthorityInfoByMenuId(sysMenu.getId());

        return ResultBean.success(sysMenu);
    }

    /**
     * 删除菜单
     * @param id
     * @return
     */
    @Override
    public ResultBean delete(String id) {
        // 检查是否存在子菜单
        int count = count(new QueryWrapper<SysMenu>().eq("parent_id", id));
        if (count > 0) {
            return ResultBean.fail("请先删除子菜单");
        }

        // 清除所有与该菜单相关的权限缓存
        authorityService.clearUserAuthorityInfoByMenuId(id);

        // 删除菜单
        removeById(id);

        // 删除角色菜单关系
        sysMenuMapper.deleteRoleMenuByMenuId(id);

        return ResultBean.success();
    }

    /**
     * 判断是否存在子菜单
     * @param id
     * @return
     */
    private Boolean hasChildren(String id){
        QueryWrapper queryWrapper = new QueryWrapper();
        queryWrapper.eq("parent_id",id);
        Integer count = sysMenuMapper.selectCount(queryWrapper);
        return count > 0;
    }

    /**
     * 构建菜单树形数据
     * @return
     */
    private List<SysMenu> buildMenuTree(List<SysMenu> sysMenuList){
        List<SysMenu> menuTree = new ArrayList<>();
        sysMenuList.forEach(sysMenu -> {
            // 找出所有根节点
            if(sysMenu.getParentId().equals("0")){
                menuTree.add(sysMenu);
            }

            // 为每个节点设置子节点
            sysMenuList.forEach(sysMenuChild -> {
                if(sysMenu.getId().equals(sysMenuChild.getParentId())){
                    sysMenu.getChildren().add(sysMenuChild);
                }
            });
        });
        return  menuTree;
    }

    /**
     * 实体转 DTO
     * @param menuTree
     * @return
     */
    private List<SysMenuDto> convert(List<SysMenu> menuTree) {
        List<SysMenuDto> menuDtos = new ArrayList<>();
        menuTree.forEach(m -> {
            SysMenuDto dto = new SysMenuDto();
            dto.setId(m.getId());
            dto.setName(m.getName());
            dto.setIcon(m.getIcon());
            dto.setPath(m.getPath());
            dto.setPerms(m.getPerms());
            dto.setComponent(m.getComponent());

            // 递归处理子节点
            if (m.getChildren().size() > 0) {
                dto.setChildren(convert(m.getChildren()));
            }
            menuDtos.add(dto);
        });
        return menuDtos;
    }
}
