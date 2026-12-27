package com.insight.utils.pojo.user;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.insight.utils.Util;
import com.insight.utils.pojo.auth.OpenId;
import com.insight.utils.pojo.base.BaseXo;

import java.util.List;
import java.util.Objects;

/**
 * @author 宣炳刚
 * @date 2018/1/4
 * @remark 用户实体类
 */
public class UserBase extends BaseXo {

    /**
     * 用户ID
     */
    private Long id;

    /**
     * 用户类型
     */
    private Integer type;

    /**
     * 用户编码
     */
    private String code;

    /**
     * 登录账号
     */
    private String account;

    /**
     * 用户姓名
     */
    private String name;

    /**
     * 用户手机号
     */
    private String mobile;

    /**
     * 用户E-mail
     */
    private String email;

    /**
     * 第三方OpenId
     */
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private List<OpenId> openIds;

    /**
     * 微信昵称
     */
    private String nickname;

    /**
     * 用户头像
     */
    private String headImg;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Integer getType() {
        return type == null ? 0 : type;
    }

    public void setType(Integer type) {
        this.type = type;
    }

    public String getCode() {
        return Util.isEmpty(code) ? null : code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getAccount() {
        return Util.isEmpty(account) ? null : account;
    }

    public void setAccount(String account) {
        this.account = account;
    }

    public String getName() {
        return Util.isEmpty(name) ? null : name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getMobile() {
        return Util.isEmpty(mobile) ? null : mobile;
    }

    public void setMobile(String mobile) {
        this.mobile = mobile;
    }

    public String getEmail() {
        return Util.isEmpty(email) ? null : email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public List<OpenId> getOpenIds() {
        return openIds;
    }

    public void setOpenIds(List<OpenId> openIds) {
        this.openIds = openIds;
    }

    public String getNickname() {
        return Util.isEmpty(nickname) ? null : nickname;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    public String getHeadImg() {
        return Util.isEmpty(headImg) ? null : headImg;
    }

    public void setHeadImg(String headImg) {
        this.headImg = headImg;
    }

    public Boolean mobileEquals(String mobile) {
        return Objects.equals(this.mobile, mobile);
    }

    @JsonIgnore
    public boolean isEquals(UserBase user) {
        if (this == user) return true;
        if (user == null) return false;

        if (account != null && user.account != null && account.equals(user.account)) return true;
        if (mobile != null && user.mobile != null && mobile.equals(user.mobile)) return true;
        return email != null && user.email != null && email.equals(user.email);
    }
}
