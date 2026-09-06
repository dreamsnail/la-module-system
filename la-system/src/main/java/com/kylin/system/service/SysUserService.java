package com.kylin.system.service;

import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.kylin.common.core.enums.UniqueCheck;
import com.kylin.common.core.exception.ServiceException;
import com.kylin.common.core.security.SecurityUtils;
import com.kylin.common.core.service.impl.DataServiceImpl;
import com.kylin.system.entity.*;
import com.kylin.system.mapper.*;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.Resource;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * 系统用户 服务层处理
 *
 * @author wuhao
 * @since 1.0 - 2021-03-28
 */
@Service
public class SysUserService extends DataServiceImpl<SysUserMapper, SysUser> {

    /** HTML 标签换行符*/
    private static final String HTML_LINE_FEED = "<br/>";
    /** USERNAME 数据库字段名*/
    private static final String USER_NAME_FIELD = "user_name";

    @Resource
    private SysRoleMapper roleMapper;

    @Resource
    private SysPostMapper postMapper;

    @Resource
    private SysUserRoleMapper userRoleMapper;

    @Resource
    private SysUserPostMapper userPostMapper;

    /**
     * 通过用户名查询用户
     *
     * @param userName 用户名
     * @return 用户对象信息
     */
    public SysUser selectUserByUserName(String userName)
    {
        SysUser where = new SysUser();
        where.getQueryWrapper().eq(USER_NAME_FIELD, userName);
        return mapper.selectOne(where.getQueryWrapper());
    }

    /**
     * 通过手机号查询用户
     * @param phone 手机号
     * @return
     * @author wuhao
     * @since 2.2.3 - 2021/7/27
     */
    public SysUser selectUserByPhone(String phone) {
        SysUser where = new SysUser();
        where.getQueryWrapper().eq("phone", phone);
        return mapper.selectOne(where.getQueryWrapper());
    }

    /**
     * 查询用户所属角色组
     *
     * @param userName 用户名
     * @return 结果
     */
    public String selectUserRoleGroup(String userName)
    {
        List<SysRole> list = roleMapper.selectRolesByUserName(userName);
        StringBuilder idsStr = new StringBuilder();
        for (SysRole role : list)
        {
            idsStr.append(role.getRoleName()).append(",");
        }
        if (StringUtils.isNotEmpty(idsStr.toString()))
        {
            return idsStr.substring(0, idsStr.length() - 1);
        }
        return idsStr.toString();
    }

    /**
     * 查询用户所属岗位组
     *
     * @param userName 用户名
     * @return 结果
     */
    public String selectUserPostGroup(String userName)
    {
        List<SysPost> list = postMapper.selectPostsByUserName(userName);
        StringBuilder idsStr = new StringBuilder();
        for (SysPost post : list)
        {
            idsStr.append(post.getPostName()).append(",");
        }
        if (StringUtils.isNotEmpty(idsStr.toString()))
        {
            return idsStr.substring(0, idsStr.length() - 1);
        }
        return idsStr.toString();
    }

    /**
     * 校验用户名称是否唯一
     *
     * @param userName 用户名称
     * @return 结果
     */
    public UniqueCheck checkUserNameUnique(String userName)
    {
        SysUser where = new SysUser();
        where.getQueryWrapper().eq(USER_NAME_FIELD, userName);
        long count = mapper.selectCount(where.getQueryWrapper());
        if (count > 0)
        {
            return UniqueCheck.NOT_UNIQUE;
        }
        return UniqueCheck.UNIQUE;
    }

    /**
     * 校验用户是否允许操作
     *
     * @param user 用户信息
     */
    public void checkUserAllowed(SysUser user)
    {
        if (ObjectUtils.isNotEmpty(user.getId()) && user.isAdmin())
        {
            throw new ServiceException("不允许操作超级管理员用户");
        }
    }

    /**
     * 新增保存用户信息
     *
     * @param user 用户信息
     * @return 结果
     */
    @Transactional(rollbackFor = Exception.class)
    public int insertUser(SysUser user)
    {
        // 验证是否存在这个用户
        UniqueCheck result = checkUserNameUnique(user.getUserName());
        if (result != UniqueCheck.UNIQUE) {
            throw new ServiceException("新增用户'" + user.getUserName() + "'失败，登录账号已存在");
        }
        // 新增用户信息
        user.perInsert();
        if(StringUtils.isBlank(user.getPassword())) {
            user.setPassword(SecurityUtils.encryptPassword("User@123"));
        }
        int rows = mapper.insert(user);
        // 新增用户岗位关联
        insertUserPost(user);
        // 新增用户与角色管理
        insertUserRole(user);
        return rows;
    }

    /**
     * 修改保存用户信息
     *
     * @param user 用户信息
     * @return 结果
     */
    @Transactional
    public int updateUser(SysUser user)
    {
        Long userId = user.getId();
        // 删除用户与角色关联
        userRoleMapper.deleteUserRoleByUserId(userId);
        // 新增用户与角色管理
        insertUserRole(user);
        // 删除用户与岗位关联
        userPostMapper.deleteUserPostByUserId(userId);
        // 新增用户与岗位管理
        insertUserPost(user);
        return mapper.updateById(user);
    }

    /**
     * 修改用户头像
     *
     * @param userName 用户名
     * @param avatar 头像地址
     * @return 结果
     */
    public boolean updateUserAvatar(String userName, String avatar)
    {
        UpdateWrapper<SysUser> updateWrapper = new UpdateWrapper<>();
        updateWrapper.eq(USER_NAME_FIELD, userName).set("avatar", avatar);
        return mapper.update(null, updateWrapper) > 0;
    }

    /**
     * 重置用户密码
     *
     * @param id 用户ID
     * @param password 密码
     * @return 结果
     */
    public int resetUserPwd(long id, String password)
    {
        UpdateWrapper<SysUser> updateWrapper = new UpdateWrapper<>();
        updateWrapper.eq("id", id).set("password", password);
        return mapper.update(null, updateWrapper);
    }

    /**
     * 新增用户角色信息
     *
     * @param user 用户对象
     */
    public void insertUserRole(SysUser user)
    {
        List<Long> roles = user.getRoleIds();
        if (ObjectUtils.isNotEmpty(roles))
        {
            // 新增用户与角色管理
            List<SysUserRole> list = new ArrayList<>();
            for (Long roleId : roles)

            {
                SysUserRole ur = new SysUserRole();
                ur.setUserId(user.getId());
                ur.setRoleId(roleId);
                list.add(ur);
            }
            if (!list.isEmpty())
            {
                userRoleMapper.batchUserRole(list);
            }
        }
    }

    /**
     * 新增用户岗位信息
     *
     * @param user 用户对象
     */
    public void insertUserPost(SysUser user)
    {
        Long[] posts = user.getPostIds();
        if (ObjectUtils.isNotEmpty(posts))
        {
            // 新增用户与岗位管理
            List<SysUserPost> list = new ArrayList<>();
            for (Long postId : posts)
            {
                SysUserPost up = new SysUserPost();
                up.setUserId(user.getId());
                up.setPostId(postId);
                list.add(up);
            }
            if (!list.isEmpty())
            {
                userPostMapper.batchUserPost(list);
            }
        }
    }

    /**
     * 通过用户ID删除用户
     *
     * @param userId 用户ID
     * @return 结果
     */
    public int deleteUserById(Long userId)
    {
        // 删除用户与角色关联
        userRoleMapper.deleteUserRoleByUserId(userId);
        // 删除用户与岗位表
        userPostMapper.deleteUserPostByUserId(userId);
        return mapper.deleteById(userId);
    }

    /**
     * 批量删除用户信息
     *
     * @param userIds 需要删除的用户ID
     * @return 结果
     */
    public int deleteUserByIds(Long[] userIds)
    {
        for (Long userId : userIds)
        {
            checkUserAllowed(new SysUser(userId));
        }
        return mapper.deleteBatchIds(Arrays.asList(userIds));
    }

    /**
     * 导入用户数据
     *
     * @param userList 用户数据列表
     * @param isUpdateSupport 是否更新支持，如果已存在，则进行更新数据
     * @param operName 操作用户
     * @return 结果
     */
    @Transactional(rollbackFor = Exception.class)
    public String importUser(List<SysUser> userList, Boolean isUpdateSupport, Long operName)
    {
        if (ObjectUtils.isEmpty(userList))
        {
            throw new ServiceException("导入用户数据不能为空！");
        }
        int successNum = 0;
        int failureNum = 0;
        StringBuilder successMsg = new StringBuilder();
        StringBuilder failureMsg = new StringBuilder();
        String password = ""; //configService.selectConfigByKey("sys.user.initPassword");
        for (SysUser user : userList)
        {
            try
            {
                // 验证是否存在这个用户
                UniqueCheck result = checkUserNameUnique(user.getUserName());
                if (UniqueCheck.UNIQUE.equals(result))
                {
                    // todo
//                    user.setPassword(SecurityUtils.encryptPassword(password));
                    user.setCreateBy(operName);
                    this.insertUser(user);
                    successNum++;
                    successMsg.append(HTML_LINE_FEED + successNum + "、账号 " + user.getUserName() + " 导入成功");
                }
                else if (Boolean.TRUE.equals(isUpdateSupport))
                {
                    user.setUpdateBy(operName);
                    this.updateUser(user);
                    successNum++;
                    successMsg.append(HTML_LINE_FEED + successNum + "、账号 " + user.getUserName() + " 更新成功");
                }
                else
                {
                    failureNum++;
                    failureMsg.append(HTML_LINE_FEED + failureNum + "、账号 " + user.getUserName() + " 已存在");
                }
            }
            catch (Exception e)
            {
                failureNum++;
                String msg = HTML_LINE_FEED + failureNum + "、账号 " + user.getUserName() + " 导入失败：";
                failureMsg.append(msg + e.getMessage());
                log.error(msg, e);
            }
        }
        if (failureNum > 0)
        {
            failureMsg.insert(0, "很抱歉，导入失败！共 " + failureNum + " 条数据格式不正确，错误如下：");
            throw new ServiceException(failureMsg.toString());
        }
        else
        {
            successMsg.insert(0, "恭喜您，数据已全部导入成功！共 " + successNum + " 条，数据如下：");
        }
        return successMsg.toString();
    }


}
