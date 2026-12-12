package com.insight.utils;

import com.insight.utils.pojo.base.Reply;

import java.util.ArrayList;

/**
 * @author 作者
 * @date 2017年9月5日
 * @remark Reply帮助类
 */
public final class ReplyHelper {

    /**
     * 请求成功
     *
     * @return Reply
     */
    public static Reply success() {
        Reply reply = new Reply();
        reply.setCode(200);
        reply.setMessage("请求成功");

        return reply;
    }

    /**
     * 请求成功
     *
     * @param data 数据
     * @return Reply
     */
    public static Reply success(Object data) {
        Reply reply = new Reply();
        reply.setCode(200);
        reply.setData(data);
        reply.setMessage("请求成功");

        return reply;
    }

    /**
     * 请求成功
     *
     * @param data   数据
     * @param option 选项
     * @return Reply
     */
    public static Reply success(Object data, Object option) {
        Reply reply = new Reply();
        reply.setCode(200);
        reply.setData(data);
        reply.setOption(option);
        reply.setMessage("请求成功");

        return reply;
    }

    /**
     * 请求成功
     *
     * @param data   数据
     * @param option 选项
     * @param msg    提示信息
     * @return Reply
     */
    public static Reply success(Object data, Object option, String msg) {
        Reply reply = new Reply();
        reply.setCode(200);
        reply.setData(data);
        reply.setOption(option);
        reply.setMessage(msg);

        return reply;
    }

    /**
     * 请求成功
     *
     * @param data 数据
     * @param msg  消息
     * @return Reply
     */
    public static Reply success(Object data, String msg) {
        Reply reply = new Reply();
        reply.setCode(200);
        reply.setData(data);
        reply.setMessage(msg);

        return reply;
    }

    public static Reply resultIsEmpty() {
        Reply reply = new Reply();
        reply.setCode(200);
        reply.setData(new ArrayList<>());
        reply.setMessage("没有查询到符合条件的数据");
        reply.setOption(0);

        return reply;
    }

    /**
     * 创建数据成功
     *
     * @param data 数据
     * @return Reply
     */
    public static Reply created(Object data) {
        Reply reply = new Reply();
        reply.setCode(201);
        reply.setData(data);
        reply.setMessage("创建数据成功");

        return reply;
    }

    /**
     * 服务端错误
     *
     * @return Reply
     */
    public static Reply fail() {
        return fail("请求失败");
    }

    /**
     * 服务端错误
     *
     * @param msg 消息
     * @return Reply
     */
    public static Reply fail(String msg) {
        return fail(400, msg);
    }

    /**
     * 服务端错误
     *
     * @param code 错误代码
     * @param msg  消息
     * @return Reply
     */
    public static Reply fail(Integer code, String msg) {
        return fail(code, null, msg);
    }

    /**
     * 服务端错误
     *
     * @param data 数据
     * @param msg  消息
     * @return Reply
     */
    public static Reply fail(Object data, String msg) {
        return fail(400, data, msg);
    }

    /**
     * 服务端错误
     *
     * @param code 错误代码
     * @param data 数据
     * @param msg  消息
     * @return Reply
     */
    public static Reply fail(Integer code, Object data, String msg) {
        Reply reply = new Reply();
        reply.setCode(code);
        reply.setMessage(msg);
        reply.setData(data);

        return reply;
    }

    /**
     * 用户组织不唯一
     *
     * @param data 数据
     * @return Reply
     */
    public static Reply isMultiTenant(Object data) {
        Reply reply = new Reply();
        reply.setCode(426);
        reply.setData(data);
        reply.setMessage("用户组织不唯一，请选择要登录的组织");

        return reply;
    }

    /**
     * 用户不存在
     *
     * @param data 数据
     * @return Reply
     */
    public static Reply notExist(Object data) {
        Reply reply = new Reply();
        reply.setCode(414);
        reply.setData(data);
        reply.setMessage("用户不存在");

        return reply;
    }

    /**
     * 用户不存在
     *
     * @param msg 消息
     * @return Reply
     */
    public static Reply notExist(String msg) {
        Reply reply = new Reply();
        reply.setCode(414);
        reply.setMessage(msg);

        return reply;
    }

    /**
     * 非法账户
     *
     * @return Reply
     */
    public static Reply accountExist() {
        return fail(412, "用户已存在");
    }

    /**
     * 非法账户
     *
     * @return Reply
     */
    public static Reply invalidAccount() {
        return fail(411, "非法的账户名");
    }

    /**
     * 非法口令
     *
     * @return Reply
     */
    public static Reply invalidPassword() {
        Reply reply = new Reply();
        reply.setCode(420);
        reply.setMessage("密码错误");

        return reply;
    }

    /**
     * 非法口令
     *
     * @param msg 消息
     * @return Reply
     */
    public static Reply invalidPassword(String msg) {
        Reply reply = new Reply();
        reply.setCode(420);
        reply.setMessage(msg);

        return reply;
    }

    /**
     * 非法code
     *
     * @return Reply
     */
    public static Reply invalidCode() {
        return fail(423, "验证码错误");
    }

    /**
     * 无效参数
     *
     * @return Reply
     */
    public static Reply invalidParam() {
        Reply reply = new Reply();
        reply.setCode(430);
        reply.setMessage("无效参数");

        return reply;
    }

    /**
     * 无效参数
     *
     * @param msg 消息
     * @return Reply
     */
    public static Reply invalidParam(String msg) {
        Reply reply = new Reply();
        reply.setCode(430);
        reply.setMessage(msg);

        return reply;
    }

    /**
     * 非法电话号码
     *
     * @return Reply
     */
    public static Reply invalidPhone() {
        return fail(431, "手机格式不正确");
    }

    /**
     * 非法email
     *
     * @return Reply
     */
    public static Reply invalidEmail() {
        return fail(432, "邮箱格式不正确");
    }

    /**
     * 服务端错误
     *
     * @param requestId 请求ID
     * @return Reply
     */
    public static Reply error(String requestId) {
        return error(requestId, "服务器繁忙");
    }

    /**
     * 服务端错误
     *
     * @param requestId 请求ID
     * @param message   错误信息
     * @return Reply
     */
    public static Reply error(String requestId, String message) {
        var reply = new Reply();

        reply.setCode(500);
        reply.setMessage(message);
        reply.setOption(requestId);
        return reply;
    }
}
