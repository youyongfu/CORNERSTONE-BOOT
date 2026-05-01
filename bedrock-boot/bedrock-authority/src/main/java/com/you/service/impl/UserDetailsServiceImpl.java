package com.you.service.impl;

import com.you.common.ResultBean;
import com.you.constant.UserConstant;
import com.you.entity.SysDict;
import com.you.entity.SysUser;
import com.you.entity.UserDetail;
import com.you.exception.ForbiddenException;
import com.you.service.AuthorityService;
import com.you.service.SysDictService;
import com.you.service.SysUserService;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * 用户详情服务实现类
 * @author yyf
 * @version 1.0
 * @date 2023/2/6
 */
@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    @Resource
    private SysUserService sysUserService;
    @Resource
    private SysDictService sysDictService;
    @Resource
    private AuthorityService authorityService;

    /**
     * 根据用户名加载用户详情
     * Spring Security 在认证时会自动调用此方法
     * @param username
     * @return
     * @throws UsernameNotFoundException
     */
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {

        // 通过用户名查询用户基本信息
        SysUser sysUser = sysUserService.getByUsername(username);

        // 用户不存在处理
        if (sysUser == null) {
            throw new UsernameNotFoundException("用户名或密码不正确");
        }

        // 获取用户状态数据字典
        ResultBean userStatuRb = sysDictService.getListByCode("USER_STATU");
        List<SysDict> sysDictList = (List<SysDict>) userStatuRb.getData();

        // 获取禁用数据字典值
        String disabledState = sysDictList.stream()
                .filter(item -> "禁用".equals(item.getName()))
                .map(item -> String.valueOf(item.getValue()))
                .findFirst()
                .orElse("");

        // 检查用户是否被禁用
        if(disabledState.equals(sysUser.getStatu())){
            throw new ForbiddenException("该账号已被禁用，请联系管理员进行解禁");
        }

        return new UserDetail(sysUser.getId(), sysUser.getUsername(), sysUser.getPassword(), getUserAuthority(sysUser.getId()));
    }

    /**
     * 获取用户权限信息（角色 + 菜单权限）
     * @param userId
     * @return
     */
    public List<GrantedAuthority> getUserAuthority(String userId){
        // 获取用户的权限字符串
        String authority = authorityService.getUserAuthorityInfo(userId);

        // 将逗号分隔的权限字符串转换为 GrantedAuthority 列表
        return AuthorityUtils.commaSeparatedStringToAuthorityList(authority);
    }
}
