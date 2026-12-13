package com.insight.utils.pojo.user;

import com.insight.utils.Json;
import com.insight.utils.pojo.auth.OpenId;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * {@link User} 单元测试
 */
class UserTest {

    @Test
    void payPassword() {
        var user = new User();
        assertNull(user.getPayPassword());

        user.setPayPassword("");
        assertNull(user.getPayPassword());

        // 支付密码不应依赖登录密码字段
        user.setPayPassword("pay");
        assertEquals("pay", user.getPayPassword());

        user.setPassword("pwd");
        assertEquals("pay", user.getPayPassword());
    }

    @Test
    void emptyStringFields() {
        var user = new User();
        assertNull(user.getAccount());
        assertNull(user.getPassword());
        assertNull(user.getUnionId());
        assertNull(user.getRemark());

        user.setAccount("");
        user.setPassword("");
        user.setUnionId("");
        user.setRemark("");
        assertNull(user.getAccount());
        assertNull(user.getPassword());
        assertNull(user.getUnionId());
        assertNull(user.getRemark());

        user.setAccount("a");
        user.setPassword("p");
        user.setUnionId("u");
        user.setRemark("r");
        assertEquals("a", user.getAccount());
        assertEquals("p", user.getPassword());
        assertEquals("u", user.getUnionId());
        assertEquals("r", user.getRemark());
    }

    @Test
    void booleanFields() {
        var user = new User();
        assertFalse(user.getBuiltin());
        assertFalse(user.getInvalid());

        user.setBuiltin(true);
        user.setInvalid(true);
        assertTrue(user.getBuiltin());
        assertTrue(user.getInvalid());

        user.setBuiltin(false);
        user.setInvalid(false);
        assertFalse(user.getBuiltin());
        assertFalse(user.getInvalid());
    }

    @Test
    void sensitiveFieldsIgnored() {
        var user = new User();
        user.setAccount("account");
        user.setPassword("pwd");
        user.setPayPassword("pay");
        user.setUnionId("union");
        user.setOpenIds(List.of(new OpenId("app", "open")));

        var json = Json.toJson(user);
        assertTrue(json.contains("\"account\":\"account\""));
        assertFalse(json.contains("password"));
        assertFalse(json.contains("payPassword"));
        assertFalse(json.contains("unionId"));
        assertFalse(json.contains("openIds"));
    }
}
