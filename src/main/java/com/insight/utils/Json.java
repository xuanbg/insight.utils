package com.insight.utils;


import com.insight.utils.common.Base64Encryptor;
import com.insight.utils.pojo.auth.TokenKey;
import com.insight.utils.pojo.base.BusinessException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import tools.jackson.core.JacksonException;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ext.javatime.deser.LocalDateDeserializer;
import tools.jackson.databind.ext.javatime.deser.LocalDateTimeDeserializer;
import tools.jackson.databind.ext.javatime.deser.LocalTimeDeserializer;
import tools.jackson.databind.ext.javatime.ser.LocalDateSerializer;
import tools.jackson.databind.ext.javatime.ser.LocalDateTimeSerializer;
import tools.jackson.databind.ext.javatime.ser.LocalTimeSerializer;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.module.SimpleModule;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;

import static com.insight.utils.DateTime.*;

/**
 * @author duxl
 * @date 2017年8月22日
 * @remark Json工具类
 */
public final class Json {
    private static final Logger LOGGER = LoggerFactory.getLogger(Json.class);
    private static final JsonMapper MAPPER;

    static {
        var module = new SimpleModule();

        module.addSerializer(LocalDateTime.class, new LocalDateTimeSerializer(DATETIME_FORMATTER));
        module.addSerializer(LocalDate.class, new LocalDateSerializer(DATE_FORMATTER));
        module.addSerializer(LocalTime.class, new LocalTimeSerializer(TIME_FORMATTER));

        module.addDeserializer(LocalDateTime.class, new LocalDateTimeDeserializer(DATETIME_FORMATTER));
        module.addDeserializer(LocalDate.class, new LocalDateDeserializer(DATE_FORMATTER));
        module.addDeserializer(LocalTime.class, new LocalTimeDeserializer(TIME_FORMATTER));
        MAPPER = JsonMapper.builder().addModule(module).build();
    }

    /**
     * 将bean转换成json
     *
     * @param obj bean对象
     * @return json
     */
    public static String toJson(Object obj) {
        if (obj == null) {
            return null;
        }

        try {
            return obj instanceof String s ? s : MAPPER.writeValueAsString(obj);
        } catch (JacksonException e) {
            throw new BusinessException("对象序列化失败！失败原因是：" + e.getMessage());
        }
    }

    /**
     * 将 Java 对象序列化为格式化的 JSON 字符串（便于阅读）
     *
     * @param obj 待序列化的对象
     * @return 格式化后的 JSON 字符串
     */
    public static String toPrettyJson(Object obj) {
        if (obj == null) {
            return null;
        }

        try {
            return MAPPER.writerWithDefaultPrettyPrinter().writeValueAsString(obj);
        } catch (JacksonException e) {
            throw new BusinessException("对象序列化失败！失败原因是：" + e.getMessage());
        }
    }

    /**
     * 克隆一个对象或将一个对象转换成新的类型并复制相同属性的值
     *
     * @param type bean类型
     * @param <T>  泛型
     * @return bean
     */
    public static <T> T toBean(Object obj, Class<T> type) {
        var json = toJson(obj);
        return toBean(json, type);
    }

    /**
     * 把json字符串转换为相应的JavaBean对象
     *
     * @param json json数据
     * @param type bean 类型
     * @param <T>  泛型
     * @return bean
     */
    public static <T> T toBean(String json, Class<T> type) {
        if (json == null || json.isEmpty()) {
            return null;
        }

        if (type == String.class) {
            return type.cast(json);
        }

        try {
            LOGGER.debug("JSON字符串是：{}", json);
            return MAPPER.readValue(json, type);
        } catch (JacksonException e) {
            if (!json.stripLeading().startsWith("{")) {
                return null;
            }

            throw new BusinessException("对象序列化失败！失败原因是：" + e.getMessage() + "  JSON字符串是：" + json);
        }
    }

    /**
     * 将json转换成指定类型的集合
     *
     * @param obj  对象
     * @param type 集合元素类型
     * @param <T>  泛型
     * @return List
     */
    public static <T> List<T> toList(Object obj, Class<T> type) {
        var json = toJson(obj);
        return toList(json, type);
    }

    /**
     * 将json转换成指定类型的集合
     *
     * @param json json数据
     * @param type 集合元素类型
     * @param <T>  泛型
     * @return List
     */
    public static <T> List<T> toList(String json, Class<T> type) {
        if (json == null || json.isEmpty()) {
            return null;
        }

        if (!json.stripLeading().startsWith("[")) {
            return null;
        }

        try {
            LOGGER.debug("JSON字符串是：{}", json);
            var javaType = MAPPER.getTypeFactory().constructParametricType(List.class, type);
            return MAPPER.readValue(json, javaType);
        } catch (JacksonException e) {
            throw new BusinessException("对象序列化失败！失败原因是：" + e.getMessage() + "  JSON字符串是：" + json);
        }
    }

    /**
     * 将对象转换为HashMap
     *
     * @param obj 对象
     * @return hashmap
     */
    public static Map<String, Object> toMap(Object obj) {
        var json = toJson(obj);
        return toMap(json);
    }

    /**
     * 将json字符串转换为HashMap
     *
     * @param json json
     * @return hashmap
     */
    public static Map<String, Object> toMap(String json) {
        if (json == null || json.isEmpty()) {
            return null;
        }

        if (!json.stripLeading().startsWith("{")) {
            return null;
        }

        try {
            LOGGER.debug("JSON字符串是：{}", json);
            return MAPPER.readValue(json, new TypeReference<HashMap<String, Object>>() {
            });
        } catch (JacksonException e) {
            throw new BusinessException("对象序列化失败！失败原因是：" + e.getMessage() + "  JSON字符串是：" + json);
        }
    }

    /**
     * 将对象转换为TreeMap
     *
     * @param obj 对象
     * @return TreeMap
     */
    public static TreeMap<String, Object> toTreeMap(Object obj) {
        var json = toJson(obj);
        return toTreeMap(json);
    }

    /**
     * 将json字符串转换为TreeMap
     *
     * @param json json
     * @return TreeMap
     */
    public static TreeMap<String, Object> toTreeMap(String json) {
        if (json == null || json.isEmpty()) {
            return null;
        }

        if (!json.stripLeading().startsWith("{")) {
            return null;
        }

        try {
            LOGGER.debug("JSON字符串是：{}", json);
            return MAPPER.readValue(json, new TypeReference<>() {
            });
        } catch (JacksonException e) {
            throw new BusinessException("对象序列化失败！失败原因是：" + e.getMessage() + "  JSON字符串是：" + json);
        }
    }

    /**
     * 将对象转换为值为String类型的HashMap
     *
     * @param obj 对象
     * @return hashmap
     */
    public static Map<String, String> toStringValueMap(Object obj) {
        var json = toJson(obj);
        return toStringValueMap(json);
    }

    /**
     * 将Json字符串转换为值为String类型的HashMap
     *
     * @param json json字符串
     * @return hashmap
     */
    public static Map<String, String> toStringValueMap(String json) {
        if (json == null || json.isEmpty()) {
            return null;
        }

        if (!json.stripLeading().startsWith("{")) {
            return null;
        }

        try {
            LOGGER.debug("JSON字符串是：{}", json);
            var map = MAPPER.readValue(json, new TypeReference<TreeMap<String, Object>>() {
            });
            var result = new TreeMap<String, String>();
            map.forEach((k, v) -> {
                if (k != null && v != null) {
                    result.put(k, v instanceof String s ? s : toJson(v));
                }
            });

            return result;
        } catch (JacksonException e) {
            throw new BusinessException("对象序列化失败！失败原因是：" + e.getMessage() + "  JSON字符串是：" + json);
        }
    }

    /**
     * 先把bean转换为json字符串，再把json字符串进行base64编码
     *
     * @param obj bean
     * @return base64编码的Json
     */
    public static String toBase64(Object obj) {
        var json = toJson(obj);
        if (json == null || json.isEmpty()) {
            return null;
        }

        return Base64Encryptor.encode(json);
    }

    /**
     * 把base64编码过的json字符串转换为相应的JavaBean对象
     * 先转换为json字符串，再转换为bean
     *
     * @param base64Str base64编码过的json字符串
     * @param type      bean类型
     * @param <T>       泛型
     * @return bean
     */
    public static <T> T toBeanFromBase64(String base64Str, Class<T> type) {
        var json = Base64Encryptor.decodeToString(base64Str);
        return toBean(json, type);
    }

    /**
     * 从base64码解析AccessToken
     *
     * @param base64Str accesstoken str
     * @return AccessToken
     */
    public static TokenKey toToken(String base64Str) {
        return toBeanFromBase64(base64Str, TokenKey.class);
    }

    /**
     * 获取json中的某个字段值
     *
     * @param json json字符串
     * @param name 字段名称
     * @param type bean 类型
     * @return 字段值
     */
    public static <T> T getValue(String json, String name, Class<T> type) {
        var value = getValue(json, name);
        return value == null ? null : MAPPER.convertValue(value, type);
    }

    /**
     * 获取json中的某个字段值
     *
     * @param json json字符串
     * @param name 字段名称
     * @param type bean 类型
     * @return 字段值
     */
    public static <T> List<T> getListValue(String json, String name, Class<T> type) {
        var value = getValue(json, name);
        return value == null ? null : toList(value, type);
    }

    /**
     * 获取json中的某个字段值
     *
     * @param json json字符串
     * @param name 字段名称
     * @return 字段值
     */
    public static Object getValue(String json, String name) {
        var map = toMap(json);
        return map == null ? null : map.get(name);
    }
}
