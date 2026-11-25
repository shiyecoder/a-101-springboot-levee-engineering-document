package com.dike.doc.service;

import com.dike.doc.common.PageResult;
import com.dike.doc.entity.SysUser;

import java.util.List;
import java.util.Map;

/**
 * 系统用户服务接口
 *
 * <p>定义系统用户管理相关的业务方法，包括：</p>
 * <ul>
 *     <li>用户的增删改查操作</li>
 *     <li>用户密码管理（修改密码、重置密码）</li>
 *     <li>用户头像更新</li>
 *     <li>用户统计信息查询</li>
 * </ul>
 *
 * @author dike
 * @version 1.0
 */
public interface SysUserService {

    /**
     * 根据ID查询用户信息
     *
     * @param id 用户ID
     * @return 用户实体对象，不存在时返回null
     */
    SysUser findById(Long id);

    /**
     * 根据用户名查询用户信息
     * <p>主要用于登录验证、用户名唯一性校验等场景</p>
     *
     * @param username 用户名
     * @return 用户实体对象，不存在时返回null
     */
    SysUser findByUsername(String username);

    /**
     * 分页查询用户列表
     * <p>支持根据用户名、真实姓名、角色ID进行条件筛选</p>
     *
     * @param username 用户名（模糊查询，可为null）
     * @param realName 真实姓名（模糊查询，可为null）
     * @param roleId   角色ID（精确查询，可为null）
     * @param pageNum  当前页码（从1开始）
     * @param pageSize 每页显示条数
     * @return 分页结果，包含总记录数和当前页数据列表
     */
    PageResult<SysUser> findList(String username, String realName, Long roleId, int pageNum, int pageSize);

    /**
     * 新增用户
     * <p>包含以下操作：</p>
     * <ul>
     *     <li>对用户密码进行BCrypt加密</li>
     *     <li>插入用户基本信息</li>
     *     <li>插入用户与角色的关联关系</li>
     * </ul>
     *
     * @param user 用户实体对象（需包含roleId字段）
     */
    void add(SysUser user);

    /**
     * 更新用户信息
     * <p>包含以下操作：</p>
     * <ul>
     *     <li>更新用户基本信息</li>
     *     <li>删除原有的用户角色关联关系</li>
     *     <li>插入新的用户角色关联关系</li>
     * </ul>
     *
     * @param user 用户实体对象（需包含roleId字段）
     */
    void update(SysUser user);

    /**
     * 删除用户
     * <p>同时删除用户的角色关联关系</p>
     *
     * @param id 用户ID
     */
    void delete(Long id);

    /**
     * 更新用户头像
     *
     * @param id     用户ID
     * @param avatar 新头像的文件路径
     */
    void updateAvatar(Long id, String avatar);

    /**
     * 修改用户密码
     * <p>需要先验证旧密码是否正确，验证通过后再更新为新密码</p>
     *
     * @param id          用户ID
     * @param oldPassword 旧密码（明文）
     * @param newPassword 新密码（明文，方法内部会进行加密）
     * @throws RuntimeException 当旧密码验证失败时抛出异常
     */
    void updatePassword(Long id, String oldPassword, String newPassword);

    /**
     * 重置用户密码
     * <p>将指定用户的密码重置为默认密码"123456"</p>
     *
     * @param id 用户ID
     */
    void resetPassword(Long id);

    /**
     * 统计用户总数
     *
     * @return 系统中的用户总数
     */
    int countTotal();

    /**
     * 按角色统计用户数量
     * <p>返回每个角色对应的用户数量，用于数据统计展示</p>
     *
     * @return 角色用户数量列表，每个Map包含roleName和count字段
     */
    List<Map<String, Object>> countByRole();
}
