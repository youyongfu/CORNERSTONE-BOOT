package com.you.controller;

import com.you.common.ResultBean;
import com.you.dto.PasswordDto;
import com.you.entity.SysUser;
import com.you.service.SysUserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.security.Principal;

@Tag(name = "用户控制层")
@RestController
@RequestMapping("/sys/user")
public class SysUserController extends BaseController{

    @Resource
    private SysUserService sysUserService;

    @Operation(description = "获取用户信息")
    @GetMapping("/userInfo")
    public ResultBean userInfo(Principal principal){
        return sysUserService.userInfo(principal);
    }

    @Operation(description = "修改密码")
    @PostMapping("/updatePassword")
    public ResultBean updatePassword(@Validated @RequestBody PasswordDto passwordDto, Principal principal){
        return sysUserService.updatePassword(passwordDto, principal);
    }

    @Operation(description = "重置密码")
    @PostMapping("/repass")
    public ResultBean repass(@PathVariable(name = "id") String id){
        return sysUserService.rePass(id);
    }

    @Operation(description = "上传头像")
    @PostMapping("/uploadAvatar")
    @PreAuthorize("hasAuthority('sys:user:upload')")    // 上传权限
    public ResultBean uploadAvatar(MultipartFile file, Principal principal, String type) {
        return sysUserService.uploadAvatar(file, principal.getName(), type);
    }

    @Operation(description = "分页获取用户列表")
    @GetMapping("/listPage")
    @PreAuthorize("hasAuthority('sys:user:list')")  // 列表查看权限
    public ResultBean listPage(@Parameter(name ="关键字") @RequestParam String keyword,
                               @Parameter(name ="页数") @RequestParam Integer current,
                               @Parameter(name ="条数") @RequestParam Integer size){
        return sysUserService.listPage(keyword, current, size);
    }

    @Operation(description = "添加用户")
    @PostMapping("/save")
    @PreAuthorize("hasAuthority('sys:user:save')")  // 新增权限
    public ResultBean save(@Validated @RequestBody SysUser sysUser) {
        return sysUserService.saveUser(sysUser);
    }

    @Operation(description = "根据id获取用户信息")
    @GetMapping("/info/{id}")
    @PreAuthorize("hasAuthority('sys:user:list')")  // 列表查看权限
    public ResultBean info(@PathVariable(name = "id") String id) {
        return sysUserService.getInfoById(id);
    }

    @Operation(description = "更新用户")
    @PostMapping("/update")
    @PreAuthorize("hasAuthority('sys:user:update')")    // 更新权限
    public ResultBean update(@Validated @RequestBody SysUser sysUser) {
        return sysUserService.updateUser(sysUser);
    }

    @Operation(description = "根据id删除用户")
    @Transactional
    @PostMapping("/delete")
    @PreAuthorize("hasAuthority('sys:user:delete')")    // 删除权限
    public ResultBean delete(@Parameter(name ="用户id") @RequestBody String[] ids) {
        return sysUserService.delete(ids);
    }

    @Operation(description = "分配角色")
    @Transactional
    @PostMapping("/role/{id}")
    @PreAuthorize("hasAuthority('sys:user:role')")  // 分配角色权限
    public ResultBean role(@Parameter(name ="用户id") @PathVariable(name = "id") String id, @Parameter(name ="角色id") @RequestBody String[] roleIds) {
        return sysUserService.role(id,roleIds);
    }

}
