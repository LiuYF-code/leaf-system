package leaf.system.model;

import com.fasterxml.jackson.annotation.JsonAnyGetter;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

import java.io.Serial;
import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

/**
 * 系统-响应模型
 *
 * @author LiuYF
 */
@Getter
@Setter
public class ApiResponse implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 数据
     */
    private Object data;
    /**
     * 是否成功
     */
    @JsonProperty("success")
    private boolean success;
    /**
     * 信息
     */
    @JsonProperty("msg")
    private String message;
    /**
     * 数据总数
     */
    @JsonProperty("count")
    private Long count;

    @JsonProperty("code")
    private String code;

    /**
     * 扩展属性
     */
    @JsonProperty("expand")
    private Object expand;

    /**
     * 时间戳
     */
    @JsonProperty("timestamp")
    private String timestamp;

    /**
     * 动态属性
     */
    @JsonIgnore
    private Map<String, Object> properties = new HashMap<>();
    // 将所有动态属性作为顶级属性返回
    @JsonAnyGetter
    public Map<String, Object> getAdditionalProperties() {
        return properties;
    }

    public ApiResponse() {}

    public ApiResponse(Object data, boolean success, String message, Long count, String code) {
        this.data = data;
        this.success = success;
        this.message = message;
        this.count = count;
        this.code = code;
    }

    public Object get(String key) {
        return properties.get(key);
    }

    // ========== 链式调用 ==========
    public ApiResponse data(Object data) {
        this.data = data;
        return this;
    }

    public ApiResponse isSuccess(boolean success) {
        this.success = success;
        return this;
    }

    public ApiResponse doSuccess() {
        this.success = true;
        return this;
    }

    public ApiResponse doError() {
        this.success = false;
        return this;
    }

    public ApiResponse message(String message) {
        this.message = message;
        return this;
    }

    public ApiResponse count(Long count) {
        this.count = count;
        return this;
    }

    public ApiResponse count(String count) {
        try {
            this.count = Long.parseLong(count);
        } catch (Exception e) {
            this.count = 0L;
        }
        return this;
    }

    public ApiResponse code(String code) {
        this.code = code;
        return this;
    }

    public ApiResponse expand(Object expand) {
        this.expand = expand;
        return this;
    }

    public ApiResponse timestamp(String timestamp) {
        this.timestamp = timestamp;
        return this;
    }

    public ApiResponse put(String key, Object value) {
        this.properties.put(key, value);
        return this;
    }

    // ========== 快速构建 ==========
    public static ApiResponse build() {
        return new ApiResponse();
    }

    public static ApiResponse success() {
        return build().doSuccess();
    }

    public static ApiResponse success(Object data) {
        return build().doSuccess().data(data);
    }

    public static ApiResponse error() {
        return build().doError();
    }

    public static ApiResponse error(String message) {
        return build().doError().message(message);
    }

    @Override
    public String toString() {
        StringBuilder result = new StringBuilder("{\"success\": " + success);

        if (data == null) {
            result.append(",\"data\":null");
        } else if (data.getClass().getName().contains("String") || data.getClass().getName().contains("Char")) {
            result.append(",\"data\":\"").append(data.toString().replace("\"", "\\\"")).append("\"");
        } else {
            result.append(",\"data\"").append("\":").append(data);
        }

        if (message == null) {
            result.append(",\"msg\":null");
        } else {
            result.append(",\"msg\":\"").append(message.replace("\"", "\\\"")).append("\"");
        }

        if(count == null) {
            result.append(",\"count\":null");
        } else {
            result.append(",\"count\":").append(count);
        }

        if (code == null) {
            result.append(",\"code\":null");
        } else {
            result.append(",\"code\":\"").append(code.replace("\"", "\\\"")).append("\"");
        }

        if (expand == null) {
            result.append(",\"expand\":null");
        } else if (expand.getClass().getName().contains("String") || expand.getClass().getName().contains("Char")) {
            result.append(",\"expand\":\"").append(expand.toString().replace("\"", "\\\"")).append("\"");
        } else {
            result.append(",\"expand\"").append("\":").append(expand);
        }

        if (timestamp == null) {
            result.append(",\"timestamp\":null");
        } else {
            result.append(",\"timestamp\":\"").append(timestamp.replace("\"", "\\\"")).append("\"");
        }

        Object value;
        for (Map.Entry<String,Object> entry : this.properties.entrySet()) {
            value = entry.getValue();
            if (value == null) {
                result.append(",\"").append(entry.getKey().replace("\"", "\\\"")).append("\":null");
            } else if (value.getClass().getName().contains("String") || value.getClass().getName().contains("Char")) {
                result.append(",\"").append(entry.getKey().replace("\"", "\\\"")).append("\":\"").append(value.toString().replace("\"", "\\\""));
            } else {
                result.append(",\"").append(entry.getKey().replace("\"", "\\\"")).append("\":").append(value);
            }
        }
        result.append("}");
        return result.toString();
    }
}
