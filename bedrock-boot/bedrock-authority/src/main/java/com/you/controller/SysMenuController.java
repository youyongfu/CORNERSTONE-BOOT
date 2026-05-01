package com.you.controller;

import com.you.common.ResultBean;
import com.you.entity.SysMenu;
import com.you.service.SysMenuService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.security.Principal;

@Tag(name = "菜单控制层")
@RestController
@RequestMapping("/sys/menu")
public class SysMenuController extends BaseController{

    @Resource
    private SysMenuService sysMenuService;

    @Operation(description = "获取当前用户导航和权限信息")
    @GetMapping("/nav")
    public ResultBean nav(Principal principal){
        return sysMenuService.nav(principal);
    }

    @Operation(description = "分页获取一级菜单列表")
    @GetMapping("/listPage")
    @PreAuthorize("hasAuthority('sys:menu:list')")  // 列表查看权限
    public ResultBean listPage(@Parameter(name ="页数") @RequestParam Integer current,
                               @Parameter(name ="条数") @RequestParam Integer size){
        return sysMenuService.listPage(current, size);
    }

    @Operation(description = "获取子菜单列表")
    @GetMapping("/getChildrenList/{id}")
    @PreAuthorize("hasAuthority('sys:menu:list')")  // 列表查看权限
    public ResultBean getChildrenList(@Parameter(name ="父菜单id") @PathVariable(name = "id") String id){
        return sysMenuService.getChildrenList(id);
    }

    @Operation(description = "获取树形数据")
    @GetMapping("/tree")
    @PreAuthorize("hasAuthority('sys:menu:list')")  // 列表查看权限
    public ResultBean tree(){
        return ResultBean.success(sysMenuService.treeList());
    }

    @Transactional
    @Operation(description = "添加菜单")
    @PostMapping("/save")
    @PreAuthorize("hasAuthority('sys:menu:save')")  // 新增权限
    public ResultBean save(@Validated @RequestBody SysMenu sysMenu) {
        return sysMenuService.saveMenu(sysMenu);
    }

    @Operation(description = "根据id获取菜单")
    @GetMapping("/info/{id}")
    @PreAuthorize("hasAuthority('sys:menu:list')")  // 列表查看权限
    public ResultBean info(@PathVariable(name = "id") String id) {
        return ResultBean.success(sysMenuService.getById(id));
    }

    @Transactional
    @Operation(description = "更新菜单")
    @PostMapping("/update")
    @PreAuthorize("hasAuthority('sys:menu:update')")    // 更新权限
    public ResultBean update(@Validated @RequestBody SysMenu sysMenu) {
        return sysMenuService.updateMenu(sysMenu);
    }

    @Operation(description = "根据id删除菜单")
    @Transactional
    @PostMapping("/delete/{id}")
    @PreAuthorize("hasAuthority('sys:menu:delete')")    // 删除权限
    public ResultBean delete(@PathVariable("id") String id) {
        return sysMenuService.delete(id);
    }
}
