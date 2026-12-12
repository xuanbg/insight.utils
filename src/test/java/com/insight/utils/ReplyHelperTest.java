package com.insight.utils;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * {@link ReplyHelper} 单元测试
 */
class ReplyHelperTest {

    @Test
    void success() {
        var reply = ReplyHelper.success();
        assertEquals(200, reply.getCode().intValue());
        assertEquals("请求成功", reply.getMessage());
        assertNull(reply.getData());

        var data = new Object();
        reply = ReplyHelper.success(data);
        assertEquals(200, reply.getCode().intValue());
        assertSame(data, reply.getData());

        var option = new Object();
        reply = ReplyHelper.success(data, option);
        assertEquals(200, reply.getCode().intValue());
        assertSame(data, reply.getData());
        assertSame(option, reply.getOption());

        reply = ReplyHelper.success(data, option, "done");
        assertEquals(200, reply.getCode().intValue());
        assertEquals("done", reply.getMessage());
        assertSame(option, reply.getOption());

        reply = ReplyHelper.success(data, "done");
        assertEquals(200, reply.getCode().intValue());
        assertEquals("done", reply.getMessage());
        assertSame(data, reply.getData());
    }

    @Test
    void resultIsEmpty() {
        var reply = ReplyHelper.resultIsEmpty();
        assertEquals(200, reply.getCode().intValue());
        assertEquals("没有查询到符合条件的数据", reply.getMessage());
        assertEquals(0, ((Number) reply.getOption()).intValue());
        assertEquals(List.of(), reply.getData());
    }

    @Test
    void created() {
        var data = new Object();
        var reply = ReplyHelper.created(data);
        assertEquals(201, reply.getCode().intValue());
        assertEquals("创建数据成功", reply.getMessage());
        assertSame(data, reply.getData());
    }

    @Test
    void fail() {
        var reply = ReplyHelper.fail();
        assertEquals(400, reply.getCode().intValue());
        assertEquals("请求失败", reply.getMessage());

        reply = ReplyHelper.fail("boom");
        assertEquals(400, reply.getCode().intValue());
        assertEquals("boom", reply.getMessage());

        reply = ReplyHelper.fail(500, "boom");
        assertEquals(500, reply.getCode().intValue());

        var data = new Object();
        reply = ReplyHelper.fail(data, "boom");
        assertEquals(400, reply.getCode().intValue());
        assertSame(data, reply.getData());

        var option = new Object();
        reply = ReplyHelper.fail(503, option, "boom");
        assertEquals(503, reply.getCode().intValue());
        assertSame(option, reply.getData());
        assertEquals("boom", reply.getMessage());
    }

    @Test
    void accountReplies() {
        var reply = ReplyHelper.isMultiTenant("data");
        assertEquals(426, reply.getCode().intValue());
        assertEquals("用户组织不唯一，请选择要登录的组织", reply.getMessage());
        assertEquals("data", reply.getData());

        reply = ReplyHelper.notExist(new StringBuilder("data"));
        assertEquals(414, reply.getCode().intValue());
        assertEquals("用户不存在", reply.getMessage());
        assertEquals("data", reply.getData().toString());

        reply = ReplyHelper.notExist("custom");
        assertEquals(414, reply.getCode().intValue());
        assertEquals("custom", reply.getMessage());
        assertNull(reply.getData());

        assertEquals(412, ReplyHelper.accountExist().getCode().intValue());
        assertEquals("用户已存在", ReplyHelper.accountExist().getMessage());
        assertEquals(411, ReplyHelper.invalidAccount().getCode().intValue());
        assertEquals("非法的账户名", ReplyHelper.invalidAccount().getMessage());

        reply = ReplyHelper.invalidPassword();
        assertEquals(420, reply.getCode().intValue());
        assertEquals("密码错误", reply.getMessage());

        reply = ReplyHelper.invalidPassword("custom");
        assertEquals(420, reply.getCode().intValue());
        assertEquals("custom", reply.getMessage());

        reply = ReplyHelper.invalidCode();
        assertEquals(423, reply.getCode().intValue());
        assertEquals("验证码错误", reply.getMessage());

        reply = ReplyHelper.invalidParam();
        assertEquals(430, reply.getCode().intValue());
        assertEquals("无效参数", reply.getMessage());

        reply = ReplyHelper.invalidParam("custom");
        assertEquals(430, reply.getCode().intValue());
        assertEquals("custom", reply.getMessage());

        reply = ReplyHelper.invalidPhone();
        assertEquals(431, reply.getCode().intValue());
        assertEquals("手机格式不正确", reply.getMessage());

        reply = ReplyHelper.invalidEmail();
        assertEquals(432, reply.getCode().intValue());
        assertEquals("邮箱格式不正确", reply.getMessage());
    }

    @Test
    void error() {
        var reply = ReplyHelper.error("req-1");
        assertEquals(500, reply.getCode().intValue());
        assertEquals("服务器繁忙", reply.getMessage());
        assertEquals("req-1", reply.getOption());

        reply = ReplyHelper.error("req-2", "boom");
        assertEquals(500, reply.getCode().intValue());
        assertEquals("boom", reply.getMessage());
        assertEquals("req-2", reply.getOption());
    }
}
