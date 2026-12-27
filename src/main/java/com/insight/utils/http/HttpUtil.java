package com.insight.utils.http;

import com.insight.utils.Json;
import com.insight.utils.pojo.base.BusinessException;
import org.apache.http.HttpEntity;
import org.apache.http.HttpResponse;
import org.apache.http.NameValuePair;
import org.apache.http.client.entity.UrlEncodedFormEntity;
import org.apache.http.client.methods.*;
import org.apache.http.client.utils.HttpClientUtils;
import org.apache.http.entity.ContentType;
import org.apache.http.entity.StringEntity;
import org.apache.http.entity.mime.MultipartEntityBuilder;
import org.apache.http.message.BasicNameValuePair;
import org.apache.http.util.EntityUtils;

import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.util.*;

/**
 * @author 宣炳刚
 * @date 2019/9/26
 * @remark HttpClient工具类
 */
public final class HttpUtil {

    /**
     * GET方法
     *
     * @param url  URL
     * @param type 返回数据类型
     * @param <T>  泛型类型
     * @return 数据实体
     */
    public static <T> T get(String url, Class<T> type) {
        return get(url, "UTF-8", type);
    }

    /**
     * GET方法
     *
     * @param url     URL
     * @param headers 请求头
     * @param type    返回数据类型
     * @param <T>     泛型类型
     * @return 数据实体
     */
    public static <T> T get(String url, Map<String, String> headers, Class<T> type) {
        return get(url, headers, "UTF-8", type);
    }

    /**
     * GET方法
     *
     * @param url      URL
     * @param encoding 返回数据编码
     * @param type     返回数据类型
     * @param <T>      泛型类型
     * @return 数据实体
     */
    public static <T> T get(String url, String encoding, Class<T> type) {
        return get(url, null, encoding, type);
    }

    /**
     * GET方法
     *
     * @param url      URL
     * @param headers  请求头
     * @param encoding 返回数据编码
     * @param type     返回数据类型
     * @param <T>      泛型类型
     * @return 数据实体
     */
    public static <T> T get(String url, Map<String, String> headers, String encoding, Class<T> type) {
        var request = new HttpGet(url);
        var result = execute(request, headers, encoding);

        return Json.toBean(result, type);
    }

    /**
     * POST方法
     *
     * @param url  URL
     * @param type 返回数据类型
     * @param <T>  泛型类型
     * @return 数据实体
     */
    public static <T> T post(String url, Class<T> type) {
        return post(url, null, type);
    }

    /**
     * POST方法
     *
     * @param url  URL
     * @param body 请求体
     * @param type 返回数据类型
     * @param <T>  泛型类型
     * @return 数据实体
     */
    public static <T> T post(String url, Object body, Class<T> type) {
        return post(url, body, "UTF-8", type);
    }

    /**
     * POST方法
     *
     * @param url      URL
     * @param body     请求体
     * @param encoding 返回数据编码
     * @param type     返回数据类型
     * @param <T>      泛型类型
     * @return 数据实体
     */
    public static <T> T post(String url, Object body, String encoding, Class<T> type) {
        return post(url, body, new HashMap<>(), encoding, type);
    }

    /**
     * POST方法
     *
     * @param url     URL
     * @param body    请求体
     * @param headers 请求头
     * @param type    返回数据类型
     * @param <T>     泛型类型
     * @return 数据实体
     */
    public static <T> T post(String url, Object body, Map<String, String> headers, Class<T> type) {
        return post(url, body, headers, "UTF-8", type);
    }

    /**
     * POST方法
     *
     * @param url      URL
     * @param body     请求体
     * @param headers  请求头
     * @param encoding 返回数据编码
     * @param type     返回数据类型
     * @param <T>      泛型类型
     * @return 数据实体
     */
    public static <T> T post(String url, Object body, Map<String, String> headers, String encoding, Class<T> type) {
        var request = new HttpPost(url);
        var contentType = headers == null ? null : headers.get("Content-Type");
        if (contentType == null && headers != null) {
            contentType = headers.entrySet().stream()
                    .filter(e -> "Content-Type".equalsIgnoreCase(e.getKey()))
                    .map(Map.Entry::getValue)
                    .findFirst()
                    .orElse(null);
        }

        var lowerType = contentType == null ? "" : contentType.toLowerCase(Locale.ROOT);
        if (body != null) {
            if (lowerType.isEmpty() || lowerType.contains("json")) {
                var val = Json.toJson(body);
                request.setEntity(new StringEntity(val, ContentType.APPLICATION_JSON));
            } else if (lowerType.contains("multipart")) {
                var form = toStringValueMap(body);
                var multipartEntityBuilder = MultipartEntityBuilder.create();
                form.forEach(multipartEntityBuilder::addTextBody);
                request.setEntity(multipartEntityBuilder.build());
            } else if (lowerType.contains("urlencoded")) {
                var form = toStringValueMap(body);
                List<NameValuePair> list = new ArrayList<>();
                form.forEach((k, v) -> list.add(new BasicNameValuePair(k, v)));
                try {
                    request.setEntity(new UrlEncodedFormEntity(list, encoding));
                } catch (UnsupportedEncodingException e) {
                    throw new BusinessException("不支持的编码: " + encoding, e);
                }
            } else {
                throw new BusinessException("不支持的Content-Type: " + contentType);
            }
        }

        var result = execute(request, headers, encoding);
        return Json.toBean(result, type);
    }

    /**
     * PUT方法
     *
     * @param url  URL
     * @param type 返回数据类型
     * @param <T>  泛型类型
     * @return 数据实体
     */
    public static <T> T put(String url, Class<T> type) {
        return put(url, null, type);
    }

    /**
     * PUT方法
     *
     * @param url  URL
     * @param body 请求体
     * @param type 返回数据类型
     * @param <T>  泛型类型
     * @return 数据实体
     */
    public static <T> T put(String url, Object body, Class<T> type) {
        return put(url, body, "UTF-8", type);
    }

    /**
     * PUT方法
     *
     * @param url     URL
     * @param body    请求体
     * @param headers 请求头
     * @param type    返回数据类型
     * @param <T>     泛型类型
     * @return 数据实体
     */
    public static <T> T put(String url, Object body, Map<String, String> headers, Class<T> type) {
        return put(url, body, headers, "UTF-8", type);
    }

    /**
     * PUT方法
     *
     * @param url      URL
     * @param body     请求体
     * @param encoding 返回数据编码
     * @param type     返回数据类型
     * @param <T>      泛型类型
     * @return 数据实体
     */
    public static <T> T put(String url, Object body, String encoding, Class<T> type) {
        return put(url, body, null, encoding, type);
    }

    /**
     * PUT方法
     *
     * @param url      URL
     * @param body     请求体
     * @param headers  请求头
     * @param encoding 返回数据编码
     * @param type     返回数据类型
     * @param <T>      泛型类型
     * @return 数据实体
     */
    public static <T> T put(String url, Object body, Map<String, String> headers, String encoding, Class<T> type) {
        var request = new HttpPut(url);
        if (body != null) {
            HttpEntity entity = new StringEntity(Json.toJson(body), ContentType.APPLICATION_JSON);
            request.setEntity(entity);
        }

        var result = execute(request, headers, encoding);
        return Json.toBean(result, type);
    }

    /**
     * DELETE方法
     *
     * @param url  URL
     * @param type 返回数据类型
     * @param <T>  泛型类型
     * @return 数据实体
     */
    public static <T> T delete(String url, Class<T> type) {
        return delete(url, null, type);
    }

    /**
     * DELETE方法
     *
     * @param url  URL
     * @param body 请求体
     * @param type 返回数据类型
     * @param <T>  泛型类型
     * @return 数据实体
     */
    public static <T> T delete(String url, Object body, Class<T> type) {
        return delete(url, body, "UTF-8", type);
    }

    /**
     * DELETE方法
     *
     * @param url     URL
     * @param body    请求体
     * @param headers 请求头
     * @param type    返回数据类型
     * @param <T>     泛型类型
     * @return 数据实体
     */
    public static <T> T delete(String url, Object body, Map<String, String> headers, Class<T> type) {
        return delete(url, body, headers, "UTF-8", type);
    }

    /**
     * DELETE方法
     *
     * @param url      URL
     * @param body     请求体
     * @param encoding 返回数据编码
     * @param type     返回数据类型
     * @param <T>      泛型类型
     * @return 数据实体
     */
    public static <T> T delete(String url, Object body, String encoding, Class<T> type) {
        return delete(url, body, null, encoding, type);
    }

    /**
     * DELETE方法
     *
     * @param url      URL
     * @param body     请求体
     * @param headers  请求头
     * @param encoding 返回数据编码
     * @param type     返回数据类型
     * @param <T>      泛型类型
     * @return 数据实体
     */
    public static <T> T delete(String url, Object body, Map<String, String> headers, String encoding, Class<T> type) {
        var request = new HttpDeleteWithBody(url);
        if (body != null) {
            HttpEntity entity = new StringEntity(Json.toJson(body), ContentType.APPLICATION_JSON);
            request.setEntity(entity);
        }

        var result = execute(request, headers, encoding);
        return Json.toBean(result, type);
    }

    /**
     * 将请求体转换为字符串键值对表单
     *
     * @param body 请求体
     * @return 表单键值对
     */
    private static Map<String, String> toStringValueMap(Object body) {
        var map = Json.toStringValueMap(body);
        if (map == null) {
            throw new BusinessException("表单请求体必须为对象或Map");
        }

        return map;
    }

    /**
     * 发送HTTP请求
     *
     * @param request  HttpUriRequest
     * @param encoding 返回数据编码
     * @return 返回数据
     */
    private static String execute(HttpUriRequest request, Map<String, String> headers, String encoding) {
        if (headers != null) {
            headers.forEach(request::setHeader);
        }

        HttpResponse response = null;
        try {
            response = HttpClient.getHttpClient().execute(request);
            if (response == null) {
                throw new BusinessException("请求未响应");
            }

            var entity = response.getEntity();
            return entity == null ? "" : EntityUtils.toString(entity, encoding);
        } catch (IOException ex) {
            throw new BusinessException(ex.getMessage(), ex);
        } finally {
            HttpClientUtils.closeQuietly(response);
        }
    }
}
