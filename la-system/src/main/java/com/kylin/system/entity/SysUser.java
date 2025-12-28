package com.kylin.system.entity;

import cn.afterturn.easypoi.excel.annotation.Excel;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.kylin.common.core.entity.DataEntity;
import com.kylin.common.core.validator.constraint.NotRepeat;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
import java.util.Date;
import java.util.List;

/**
 * 后台用户对象
 *
 * @author wuhao
 */
@Data
@NoArgsConstructor
@TableName("sys_user")
@NotRepeat(field = "userName", message = "用户帐号已存在")
public class SysUser extends DataEntity<SysUser>
{
    /** 用户ID */
    @TableId(type=IdType.AUTO)
    private Long id;

    /** 部门ID */
    @Excel(name = "部门编号", type = 10)
    private Long deptId;

    /** 用户账号 */
    @Excel(name = "登录名称")
    @NotBlank(message = "用户账号不能为空")
    @Size(min = 0, max = 30, message = "用户账号长度不能超过100个字符")
    private String userName;

    /** 用户昵称 */
    @Excel(name = "用户名称")
    @Size(min = 0, max = 30, message = "用户昵称长度不能超过30个字符")
    private String nickName;

    /** 用户邮箱 */
    @Excel(name = "用户邮箱")
    @Email(message = "邮箱格式不正确")
    @Size(min = 0, max = 50, message = "邮箱长度不能超过50个字符")
    private String email;

    /** 手机号码 */
    @Excel(name = "手机号码")
    @Size(min = 0, max = 11, message = "手机号码长度不能超过11个字符")
    private String phone;

    /** 用户性别 */
    @Excel(name = "用户性别", dict = "sys_user_sex")
    private String sex;

    /** 用户头像 */
    private String avatar;

    /** 密码 */
    private String password;

    /** 盐加密 */
    private String salt;

    /** 用户类型 */
    private String userType;

    /** 第三方授权的ID */
    private String openid;

    /** 微信公众号ID */
    private String mpOpenid;

    /** 开放平台unionid */
    private String unionid;

    /** 身份证号 */
    private String idcard;

    /** 扩展字段 */
    private String expand;

    /** 帐号状态（0正常 1停用） */
    @Excel(name = "帐号状态", dict = "sys_normal_disable")
    private String status;

    /** 最后登录IP */
    @Excel(name = "最后登录IP")
    private String loginIp;

    /** 最后登录时间 */
    @Excel(name = "最后登录时间", width = 30, format = "yyyy-MM-dd HH:mm:ss")
    private Date loginDate;

    /** 备注 */
    @Excel(name = "备注")
    private String remarks;

    /** 部门对象 */
//    @Excels({
//        @Excel(name = "部门名称", targetAttr = "deptName", type = Type.EXPORT),
//        @Excel(name = "部门负责人", targetAttr = "leader", type = Type.EXPORT)
//    })
    @TableField(exist = false)
    private SysDept dept;

    /** 角色对象 */
    @TableField(exist = false)
    private List<SysRole> roles;

    /** 角色组 */
    @TableField(exist = false)
    private List<Long> roleIds;

    /** 岗位组 */
    @TableField(exist = false)
    private Long[] postIds;

    /** 绑定的加密狗ID */
    private Long encryptionDogId;

    public SysUser(Long userId)
    {
        this.id = userId;
    }

    public boolean isAdmin()
    {
        return isAdmin(this.id);
    }

    public static boolean isAdmin(Long userId)
    {
        return userId != null && 1L == userId;
    }

}
