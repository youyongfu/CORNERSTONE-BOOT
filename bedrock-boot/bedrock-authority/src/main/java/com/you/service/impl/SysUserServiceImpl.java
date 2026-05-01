package com.you.service.impl;

import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.you.common.ResultBean;
import com.you.config.UserConfig;
import com.you.constant.UserConstant;
import com.you.dto.PasswordDto;
import com.you.entity.*;
import com.you.mapper.SysRoleMapper;
import com.you.mapper.SysUserMapper;
import com.you.service.AuthorityService;
import com.you.service.SysDictService;
import com.you.service.SysUploadFileService;
import com.you.service.SysUserService;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.security.Principal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 用户服务实现类
 * @author yyf
 * @version 1.0
 * @date 2023/2/6
 */
@Service
public class SysUserServiceImpl extends ServiceImpl<SysUserMapper, SysUser> implements SysUserService {

    @Resource
    private SysUploadFileService uploadFileService;
    @Resource
    private PasswordEncoder passwordEncoder;
    @Resource
    private SysUserMapper sysUserMapper;
    @Resource
    private SysRoleMapper sysRoleMapper;
    @Resource
    private AuthorityService authorityService;
    @Resource
    private SysDictService sysDictService;
    @Resource
    private UserConfig userConfig;

    /**
     * 根据用户名获取用户信息
     * @param username
     * @return
     */
    @Override
    public SysUser getByUsername(String username) {
        return getOne(new QueryWrapper<SysUser>().eq("username", username));
    }

    /**
     * 获取用户信息
     * @return
     */
    @Override
    public ResultBean userInfo(Principal principal) {

        // 根据用户名查询用户
        SysUser sysUser = getByUsername(principal.getName());

        // 获取头像信息
        String url = "";
        if(StringUtils.isNotBlank(sysUser.getUploadFileId())){
            // 查询上传文件记录
            SysUploadFile sysUploadFile = uploadFileService.getById(sysUser.getUploadFileId());
            if(sysUploadFile != null){
                // 获取文件访问路径
                url = sysUploadFile.getUrl();
            }
        }

        return ResultBean.success(MapUtil.builder().put("id",sysUser.getId()).put("username",sysUser.getUsername()).put("avatar",url).build());
    }

    /**
     * 修改密码
     * @param passwordDto
     * @param principal
     * @return
     */
    @Override
    public ResultBean updatePassword(PasswordDto passwordDto, Principal principal) {
        // 验证旧密码是否正确
        SysUser sysUser = getByUsername(principal.getName());
        boolean matches = passwordEncoder.matches(passwordDto.getCurrentPass(),sysUser.getPassword());
        if(!matches){
            return ResultBean.fail("旧密码不正确");
        }

        // 加密新密码并更新
        sysUser.setPassword(passwordEncoder.encode(passwordDto.getPassword()));
        sysUser.setUpdatedTime(new Date());
        updateById(sysUser);
        return ResultBean.success("密码修改成功");
    }

    /**
     * 重置密码
     * @param userId
     * @return
     */
    @Override
    public ResultBean rePass(String userId) {
        SysUser sysUser = getById(userId);
        // 设置为默认密码
        sysUser.setPassword(passwordEncoder.encode(getDefaultPassword()));
        sysUser.setUpdatedTime(new Date());
        updateById(sysUser);
        return ResultBean.success();
    }

    /**
     * 上传头像
     * @param file
     * @param name
     * @return
     */
    @Override
    public ResultBean uploadAvatar(MultipartFile file, String name, String type) {

        // 上传图片到服务器或OSS
        SysUploadFile sysUploadFile = uploadFileService.uploadFile(file,type,true);

        // 保存上传文件id到用户表
        SysUser sysUser = getByUsername(name);
        sysUser.setUploadFileId(sysUploadFile.getId());
        updateById(sysUser);

        return ResultBean.success(sysUploadFile.getUrl());
    }

    /**
     * 分页获取用户列表
     * @param current
     * @param size
     * @return
     */
    @Override
    public ResultBean listPage(String keyword, Integer current, Integer size) {
        // 创建条件构造器
        QueryWrapper queryWrapper = new QueryWrapper();
        // // 按创建时间升序
        queryWrapper.orderByAsc("created_time");

        //添加条件
        JSONObject jsonObject = JSONObject.parseObject(keyword);
        if(jsonObject.size() > 0){
            String name = jsonObject.getString("name");
            // 模糊查询用户名
            queryWrapper.like(StrUtil.isNotBlank(name), "username", name);
        }

        // 创建分页对象
        Page<SysUser> page= new Page(current,size);

        // 执行分页查询
        Page<SysUser> pageData = sysUserMapper.selectPage(page, queryWrapper);

        return ResultBean.success(pageData);
    }

    /**
     * 添加用户
     * @param sysUser
     * @return
     */
    @Override
    public ResultBean saveUser(SysUser sysUser) {
        // 检查用户名是否已存在
        SysUser oldUser = getByUsername(sysUser.getUsername());
        if(oldUser != null){
            return ResultBean.fail("用户名已存在，无法新增！");
        }
        // 生成用户ID
        String userId = UUID.randomUUID().toString().replaceAll("-","");
        sysUser.setId(userId);

        // 设置创建时间
        sysUser.setCreatedTime(new Date());

        // 设置初始密码
        sysUser.setPassword(passwordEncoder.encode(getDefaultPassword()));

        // 保存用户
        save(sysUser);
        return ResultBean.success(sysUser);
    }

    /**
     * 根据id获取用户信息
     * @param id
     * @return
     */
    @Override
    public ResultBean getInfoById(String id) {

        // 查询用户基本信息
        SysUser sysUser = getById(id);

        // 获取该用户的角色信息
        List<SysRole> sysRoleList = sysRoleMapper.getRoleInfoByUserId(id);
        if(CollectionUtils.isNotEmpty(sysRoleList)){
            List<String> roleds = sysRoleList.stream().map(m -> m.getId()).collect(Collectors.toList());
            sysUser.setRoleIds(roleds);
        }

        return ResultBean.success(sysUser);
    }

    /**
     * 更新用户
     * @param sysUser
     * @return
     */
    @Override
    public ResultBean updateUser(SysUser sysUser) {
        // 设置更新时间
        sysUser.setUpdatedTime(new Date());

        // 更新用户
        updateById(sysUser);

        return ResultBean.success(sysUser);
    }

    /**
     * 删除用户
     * @param ids
     * @return
     */
    @Override
    public ResultBean delete(String[] ids) {

        // 删除用户基本信息
        List<String> idList = Arrays.asList(ids);
        removeByIds(idList);

        // 删除用户角色关系
        sysUserMapper.deleteUserRoleByUserId(idList);

        return ResultBean.success();
    }

    /**
     * 分配角色
     * @param id
     * @param roleIds
     * @return
     */
    @Override
    public ResultBean role(String id, String[] roleIds) {

        // 组装前端勾选的用户角色信息
        List<SysUserRole> userRoleList = new ArrayList<>();
        Arrays.stream(roleIds).forEach(roleId -> {
            SysUserRole userRole = new SysUserRole();
            userRole.setUserId(id);
            userRole.setRoleId(roleId);
            userRoleList.add(userRole);
        });

        // 删除原来的用户角色关系
        sysUserMapper.deleteUserRoleByUserId(Arrays.asList(id));

        // 保存现在的用户角色关系
        if(CollectionUtils.isNotEmpty(userRoleList)){
            sysUserMapper.batcSaveUserRole(userRoleList);
        }

        // 删除权限缓存
        SysUser sysUser = getById(id);
        authorityService.clearUserAuthorityInfo(sysUser.getUsername());

        return ResultBean.success(roleIds);
    }

    /**
     * 获取初始密码
     * @return
     */
    private String getDefaultPassword() {
        // 优先从数据字典获取
        String dictPassword = "";
        SysDict sysDict = sysDictService.getSysDictByCodeAndChildName(UserConstant.DEFAULT_PASSWORD_CODE, UserConstant.DEFAULT_PASSWORD_NAME);
        if (sysDict != null) {
            dictPassword = sysDict.getValue();
        }
        if (StringUtils.isNotBlank(dictPassword)) {
            return dictPassword;
        }

        // 从配置文件获取
        String configPassword = userConfig.getDefaultPassword();
        if (StringUtils.isNotBlank(configPassword)) {
            return configPassword;
        }

        // 使用常量兜底
        return UserConstant.DEFAULT_PASSWORD;
    }
}