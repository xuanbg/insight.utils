package com.insight.utils.pojo.user;

import com.insight.utils.Json;
import com.insight.utils.pojo.auth.OpenId;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * {@link User} / {@link UserBase} 单元测试
 */
class UserTest {

    @Test
    void sensitiveFieldsRoundTripForRedisStorage() {
        var user = new User();
        user.setName("n");
        user.setPassword("p");
        user.setPayPassword("pp");
        user.setUnionId("u");
        user.setOpenIds(List.of(new OpenId("app", "open")));

        // 用户完整信息（含密码、UnionID、OpenId）需要序列化后保存到Redis
        var json = Json.toJson(user);
        assertTrue(json.contains("\"name\":\"n\""));
        assertTrue(json.contains("\"password\":\"p\""));
        assertTrue(json.contains("\"payPassword\":\"pp\""));
        assertTrue(json.contains("\"unionId\":\"u\""));
        assertTrue(json.contains("\"openIds\":["));

        // 从Redis读取后应完整还原所有字段
        var parsed = Json.toBean(json, User.class);
        assertEquals("n", parsed.getName());
        assertEquals("p", parsed.getPassword());
        assertEquals("pp", parsed.getPayPassword());
        assertEquals("u", parsed.getUnionId());
        assertEquals(1, parsed.getOpenIds().size());
        assertEquals("app", parsed.getOpenIds().get(0).getAppId());
        assertEquals("open", parsed.getOpenIds().get(0).getOpenId());

        var fromJson = Json.toBean("""
                {"name":"n","password":"p","payPassword":"pp","unionId":"u",
                 "openIds":[{"appId":"app","openId":"open"}]}
                """, User.class);
        assertEquals("p", fromJson.getPassword());
        assertEquals("pp", fromJson.getPayPassword());
        assertEquals("u", fromJson.getUnionId());
        assertEquals(1, fromJson.getOpenIds().size());
    }

    @Test
    void passwordGettersUseOwnFields() {
        var user = new User();
        user.setPassword("p");
        assertNull(user.getPayPassword());

        user.setPayPassword("pp");
        assertEquals("pp", user.getPayPassword());

        user.setPassword("");
        assertNull(user.getPassword());
        user.setUnionId("");
        assertNull(user.getUnionId());
    }

    @Test
    void booleanGettersAreNullSafe() {
        var user = new User();
        assertFalse(user.getBuiltin());
        assertFalse(user.getInvalid());

        user.setBuiltin(true);
        user.setInvalid(true);
        assertTrue(user.getBuiltin());
        assertTrue(user.getInvalid());

        user.setBuiltin(null);
        user.setInvalid(null);
        assertFalse(user.getBuiltin());
        assertFalse(user.getInvalid());
    }

    @Test
    void userBaseDefaultsAndIsEquals() {
        var user = new TestUser();
        assertEquals(0, user.getType().intValue());
        assertNull(user.getAccount());
        assertNull(user.getCode());
        assertNull(user.getMobile());
        assertNull(user.getEmail());

        user.setAccount("a");
        assertEquals("a", user.getAccount());
        user.setEmptyFields();
        user.setType(null);
        assertEquals(0, user.getType().intValue());
        assertNull(user.getAccount());
        assertNull(user.getCode());
        assertNull(user.getMobile());
        assertNull(user.getEmail());
        assertNull(user.getNickname());
        assertNull(user.getHeadImg());

        var sameAccount = new User();
        user.setAccount("a");
        sameAccount.setAccount("a");
        assertTrue(user.isEquals(sameAccount));
        assertTrue(user.isEquals(user));
        assertFalse(user.isEquals(null));
        assertFalse(user.isEquals(new User()));

        var byMobile = new User();
        var byMobile2 = new User();
        byMobile.setMobile("m");
        byMobile2.setMobile("m");
        assertTrue(byMobile.isEquals(byMobile2));
        assertTrue(byMobile.mobileEquals("m"));
        assertFalse(byMobile.mobileEquals("m2"));
    }

    private static class TestUser extends User {
        void setEmptyFields() {
            setCode("");
            setAccount("");
            setMobile("");
            setEmail("");
            setNickname("");
            setHeadImg("");
        }
    }
}
