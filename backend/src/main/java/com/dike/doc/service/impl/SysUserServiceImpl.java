package com.dike.doc.service.impl;

import com.dike.doc.common.PageResult;
import com.dike.doc.entity.SysUser;
import com.dike.doc.entity.SysUserRole;
import com.dike.doc.mapper.SysUserMapper;
import com.dike.doc.mapper.SysUserRoleMapper;
import com.dike.doc.service.SysUserService;
import com.dike.doc.util.PasswordUtil;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * 系统用户服务实现类
 *
 * <p>实现用户管理的所有业务逻辑，包括：</p>
 * <ul>
 *     <li>用户的增删改查（CRUD）</li>
 *     <li>用户密码加密、修改与重置</li>
 *     <li>用户头像更新</li>
 *     <li>用户角色关联关系维护</li>
 *     <li>用户数据统计</li>
 * </ul>
 *
 * @author dike
 * @version 1.0
 */
@Service
public class SysUserServiceImpl implements SysUserService {

    /** 用户数据访问对象 */
    @Autowired
    private SysUserMapper userMapper;

    /** 用户角色关联数据访问对象 */
    @Autowired
    private SysUserRoleMapper userRoleMapper;

    /**
     * 根据ID查询用户信息
     *
     * @param id 用户ID
     * @return 用户实体对象
     */
    @Override
    public SysUser findById(Long id) {
        return userMapper.findById(id);
    }

    /**
     * 根据用户名查询用户信息
     * <p>主要用于登录验证和用户名唯一性校验</p>
     *
     * @param username 用户名
     * @return 用户实体对象
     */
    @Override
    public SysUser findByUsername(String username) {
        return userMapper.findByUsername(username);
    }

    /**
     * 分页查询用户列表
     * <p>使用PageHelper插件实现物理分页，支持多条件筛选</p>
     *
     * @param username 用户名（模糊查询）
     * @param realName 真实姓名（模糊查询）
     * @param roleId   角色ID（精确查询）
     * @param pageNum  当前页码
     * @param pageSize 每页条数
     * @return 分页结果
     */
    @Override
    public PageResult<SysUser> findList(String username, String realName, Long roleId,
                                         int pageNum, int pageSize) {
        /* 使用PageHelper开启分页，必须紧跟查询语句 */
        PageHelper.startPage(pageNum, pageSize);
        /* 执行带条件的查询 */
        List<SysUser> list = userMapper.findList(username, realName, roleId);
        /* 使用PageInfo包装查询结果，获取分页信息 */
        PageInfo<SysUser> pageInfo = new PageInfo<>(list);
        /* 构建并返回统一的分页结果对象 */
        return PageResult.of(pageInfo.getTotal(), pageInfo.getList());
    }

    /**
     * 新增用户
     * <p>处理流程：</p>
     * <ol>
     *     <li>使用BCrypt对用户密码进行加密</li>
     *     <li>插入用户基本信息到sys_user表</li>
     *     <li>建立用户与角色的关联关系（sys_user_role表）</li>
     * </ol>
     *
     * @param user 用户实体（需包含roleId）
     */
    @Override
    public void add(SysUser user) {
        /* 对明文密码进行BCrypt加密后再存储 */
        user.setPassword(PasswordUtil.encode(user.getPassword()));
        /* 插入用户基本信息 */
        userMapper.insert(user);
        /* 建立用户与角色的关联关系 */
        if (user.getRoleId() != null) {
            SysUserRole userRole = new SysUserRole();
            userRole.setUserId(user.getId());
            userRole.setRoleId(user.getRoleId());
            userRoleMapper.insert(userRole);
        }
    }

    /**
     * 更新用户信息
     * <p>处理流程：</p>
     * <ol>
     *     <li>更新用户基本信息</li>
     *     <li>删除用户原有的角色关联关系</li>
     *     <li>重新建立新的角色关联关系</li>
     * </ol>
     *
     * @param user 用户实体（需包含roleId）
     */
    @Override
    public void update(SysUser user) {
        /* 更新用户基本信息 */
        userMapper.update(user);
        /* 先删除用户原有的所有角色关联 */
        userRoleMapper.deleteByUserId(user.getId());
        /* 重新建立用户与角色的关联关系 */
        if (user.getRoleId() != null) {
            SysUserRole userRole = new SysUserRole();
            userRole.setUserId(user.getId());
            userRole.setRoleId(user.getRoleId());
            userRoleMapper.insert(userRole);
        }
    }

    /**
     * 删除用户
     * <p>同时清除该用户的角色关联关系</p>
     *
     * @param id 用户ID
     */
    @Override
    public void delete(Long id) {
        /* 删除用户基本信息 */
        userMapper.deleteById(id);
        /* 删除用户的角色关联关系 */
        userRoleMapper.deleteByUserId(id);
    }

    /**
     * 更新用户头像路径
     *
     * @param id     用户ID
     * @param avatar 新头像文件路径
     */
    @Override
    public void updateAvatar(Long id, String avatar) {
        userMapper.updateAvatar(id, avatar);
    }

    /**
     * 修改用户密码
     * <p>处理流程：</p>
     * <ol>
     *     <li>查询用户当前密码</li>
     *     <li>验证旧密码是否正确</li>
     *     <li>对新密码进行加密后更新</li>
     * </ol>
     *
     * @param id          用户ID
     * @param oldPassword 旧密码（明文）
     * @param newPassword 新密码（明文）
     * @throws RuntimeException 旧密码不正确时抛出
     */
    @Override
    public void updatePassword(Long id, String oldPassword, String newPassword) {
        /* 查询用户当前信息，获取加密后的密码 */
        SysUser user = userMapper.findById(id);
        /* 使用BCrypt校验旧密码是否匹配 */
        if (!PasswordUtil.matches(oldPassword, user.getPassword())) {
            throw new RuntimeException("旧密码不正确");
        }
        /* 对新密码进行加密后更新 */
        userMapper.updatePassword(id, PasswordUtil.encode(newPassword));
    }

    /**
     * 重置用户密码为默认密码"123456"
     *
     * @param id 用户ID
     */
    @Override
    public void resetPassword(Long id) {
        /* 将密码重置为默认密码"123456"的加密形式 */
        userMapper.updatePassword(id, PasswordUtil.encode("123456"));
    }

    /**
     * 统计系统中的用户总数
     *
     * @return 用户总数
     */
    @Override
    public int countTotal() {
        return userMapper.countTotal();
    }

    /**
     * 按角色统计用户数量分布
     *
     * @return 各角色的用户数量列表
     */
    @Override
    public List<Map<String, Object>> countByRole() {
        return userMapper.countByRole();
    }
}
