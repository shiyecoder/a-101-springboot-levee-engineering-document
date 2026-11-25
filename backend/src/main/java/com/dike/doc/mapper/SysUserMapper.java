package com.dike.doc.mapper;

import com.dike.doc.entity.SysUser;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 系统用户 Mapper 接口
 * 
 * 该接口定义了系统用户相关的数据库操作方法，
 * 包括用户的增删改查、头像更新、密码修改以及统计功能。
 * 对应数据库表：sys_user
 * 
 * @author dike
 */
@Mapper
public interface SysUserMapper {

    /**
     * 根据用户ID查询用户信息
     * 关联查询角色名称和角色ID
     *
     * @param id 用户ID
     * @return 用户实体对象（包含角色信息）
     */
    SysUser findById(Long id);

    /**
     * 根据用户名查询用户信息
     * 用于登录验证等场景
     *
     * @param username 用户名
     * @return 用户实体对象
     */
    SysUser findByUsername(String username);

    /**
     * 条件查询用户列表
     * 支持按用户名（模糊）、真实姓名（模糊）、角色ID进行筛选
     * 关联查询角色名称和角色ID
     *
     * @param username 用户名（可选，模糊查询）
     * @param realName 真实姓名（可选，模糊查询）
     * @param roleId   角色ID（可选，精确查询）
     * @return 用户列表
     */
    List<SysUser> findList(@Param("username") String username,
                           @Param("realName") String realName,
                           @Param("roleId") Long roleId);

    /**
     * 新增用户
     *
     * @param user 用户实体对象
     * @return 影响行数
     */
    int insert(SysUser user);

    /**
     * 更新用户信息（仅更新非空字段）
     *
     * @param user 用户实体对象
     * @return 影响行数
     */
    int update(SysUser user);

    /**
     * 根据ID删除用户
     *
     * @param id 用户ID
     * @return 影响行数
     */
    int deleteById(Long id);

    /**
     * 更新用户头像
     *
     * @param id     用户ID
     * @param avatar 头像路径
     * @return 影响行数
     */
    int updateAvatar(@Param("id") Long id, @Param("avatar") String avatar);

    /**
     * 更新用户密码
     *
     * @param id       用户ID
     * @param password 加密后的新密码
     * @return 影响行数
     */
    int updatePassword(@Param("id") Long id, @Param("password") String password);

    /**
     * 统计用户总数
     *
     * @return 用户总数
     */
    int countTotal();

    /**
     * 按角色分组统计用户数量
     * 用于首页仪表盘图表展示
     *
     * @return 角色名称及对应用户数量列表
     */
    List<Map<String, Object>> countByRole();
}
