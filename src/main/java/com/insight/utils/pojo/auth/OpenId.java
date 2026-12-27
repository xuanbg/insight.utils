package com.insight.utils.pojo.auth;

import com.insight.utils.pojo.base.BaseXo;

import java.util.Objects;

/**
 * @author 宣炳刚
 * @date 2025/8/23
 * @remark 第三方应用OpenID
 */
public class OpenId extends BaseXo {

    /**
     * 应用ID
     */
    private String appId;

    /**
     * OpenId
     */
    private String openId;

    /**
     * 构造函数
     */
    public OpenId() {
    }

    /**
     * 构造函数
     *
     * @param appId    应用ID
     * @param openId   OpenId
     */
    public OpenId(String appId, String openId) {
        this.appId = appId;
        this.openId = openId;
    }

    public String getAppId() {
        return appId;
    }

    public void setAppId(String appId) {
        this.appId = appId;
    }

    public String getOpenId() {
        return openId;
    }

    public void setOpenId(String openId) {
        this.openId = openId;
    }

    public Boolean matches(String appId) {
        return Objects.equals(this.appId, appId);
    }
}
