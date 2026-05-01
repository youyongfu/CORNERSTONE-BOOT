package com.you.controller;

import com.you.common.ResultBean;
import com.you.entity.SysDict;
import com.you.service.SysDictService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

@Tag(name = "数据字典控制层")
@RestController
@RequestMapping("/sys/dict")
public class SysDictController {

    @Resource
    private SysDictService sysDictService;

    @Operation(description = "分页获取一级数据字典列表")
    @GetMapping("/listPage")
    @PreAuthorize("hasAuthority('sys:dict:list')")   //查看权限
    public ResultBean listPage(@Parameter(name = "关键字") @RequestParam String keyword,
                               @Parameter(name = "页数") @RequestParam Integer current,
                               @Parameter(name = "条数") @RequestParam Integer size){
        return ResultBean.success(sysDictService.listPage(keyword, current, size));
    }

    @Operation(description = "获取子数据字典列表")
    @GetMapping("/getChildrenList/{id}")
    @PreAuthorize("hasAuthority('sys:dict:list')")  //查看权限
    public ResultBean getChildrenList(@Parameter(name = "父数据字典id") @PathVariable(name = "id") String id){
        return ResultBean.success(sysDictService.getChildrenList(id));
    }

    @Operation(description = "获取数据字典列表")
    @GetMapping("/tree")
    @PreAuthorize("hasAuthority('sys:dict:list')")  //查看权限
    public ResultBean list(){
        return ResultBean.success(sysDictService.treeList());
    }

    @Operation(description = "新增数据字典")
    @PostMapping("/save")
    @PreAuthorize("hasAuthority('sys:dict:save')")  //新增权限
    public ResultBean save(@Validated @RequestBody SysDict sysDict) {
        return sysDictService.saveDict(sysDict);
    }

    @Operation(description = "根据id获取数据字典")
    @GetMapping("/info/{id}")
    @PreAuthorize("hasAuthority('sys:dict:list')")  //查看权限
    public ResultBean info(@PathVariable(name = "id") String id) {
        return ResultBean.success(sysDictService.getById(id));
    }

    @Operation(description = "更新数据字典")
    @PostMapping("/update")
    @PreAuthorize("hasAuthority('sys:dict:update')")  //更新权限
    public ResultBean update(@Validated @RequestBody SysDict sysDict) {
        return sysDictService.updateDict(sysDict);
    }

    @Operation(description = "根据id删除数据字典")
    @Transactional
    @PostMapping("/delete/{id}")
    @PreAuthorize("hasAuthority('sys:dict:delete')")  //删除权限
    public ResultBean delete(@PathVariable("id") String id) {
        return sysDictService.delete(id);
    }

    @Operation(description = "根据编码获取数据字典")
    @GetMapping("/getListByCode")
    public ResultBean getListByCode(@Parameter(name = "字典编码") @RequestParam String code) {
        return sysDictService.getListByCode(code);
    }
}

