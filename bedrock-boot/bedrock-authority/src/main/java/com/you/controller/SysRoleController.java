package com.you.controller;

import com.you.common.ResultBean;
import com.you.entity.SysRole;
import com.you.service.SysRoleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

@Tag(name = "角色控制层")
@RestController
@RequestMapping("/sys/role")
public class SysRoleController extends BaseController{

    @Resource
    private SysRoleService sysRoleService;

    @Operation(description = "分页获取角色列表")
    @GetMapping("/listPage")
    @PreAuthorize("hasAuthority('sys:role:list')")  // 列表查看权限
    public ResultBean listPage(@Parameter(name = "关键字") @RequestParam String keyword,
                               @Parameter(name = "页数") @RequestParam Integer current,
                               @Parameter(name = "条数") @RequestParam Integer size){
        return sysRoleService.listPage(keyword, current, size);
    }

    @Operation(description = "获取角色列表")
    @GetMapping("/list")
    @PreAuthorize("hasAuthority('sys:role:list')")  // 列表查看权限
    public ResultBean list(){
        return ResultBean.success(sysRoleService.list());
    }

    @Operation(description = "添加角色")
    @PostMapping("/save")
    @PreAuthorize("hasAuthority('sys:role:save')")  // 新增权限
    public ResultBean save(@Validated @RequestBody SysRole sysRole) {
        return sysRoleService.saveRole(sysRole);
    }

    @Operation(description = "根据id获取角色")
    @GetMapping("/info/{id}")
    @PreAuthorize("hasAuthority('sys:role:list')")  // 列表查看权限
    public ResultBean info(@PathVariable(name = "id") String id) {
        return sysRoleService.getInfoById(id);
    }

    @Operation(description = "更新角色")
    @PostMapping("/update")
    @PreAuthorize("hasAuthority('sys:role:update')")  // 更新权限
    public ResultBean update(@Validated @RequestBody SysRole sysRole) {
        return sysRoleService.updateRole(sysRole);
    }

    @Operation(description = "根据id删除角色")
    @Transactional
    @PostMapping("/delete")
    @PreAuthorize("hasAuthority('sys:role:delete')")  // 删除权限
    public ResultBean delete(@RequestBody String[] ids) {
        return sysRoleService.delete(ids);
    }

    @Operation(description = "分配权限")
    @Transactional
    @PostMapping("/perm/{id}")
    @PreAuthorize("hasAuthority('sys:role:perm')")  // 分配菜单权限
    public ResultBean perm(@PathVariable(name = "id") String id, @Parameter(name = "菜单id") @RequestBody String[] menuIds) {
        return sysRoleService.perm(id, menuIds);
    }
}
