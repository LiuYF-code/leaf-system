package leaf.system.config;

import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.exc.InvalidFormatException;
import leaf.system.constant.message.ResponseMessage;
import leaf.system.util.HttpUtil;
import leaf.system.core.SysLog;
import leaf.system.model.ApiResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

/**
 * 系统-全局异常配置
 *
 * @author LiuYF
 */
@RestControllerAdvice
public class GlobalExceptionConfig {
    /**
     * application配置文件参数
     */
    @Autowired
    private Environment environment;

    /**
     * 全局异常拦截器
     *
     * @param e 异常信息
     */
    @ExceptionHandler(Exception.class)
    public void handleException(Exception e) {
        // 资源不存在
        if (e instanceof NoResourceFoundException) {
            return;
        }

        // 解析请求参数格式错误
        ApiResponse validParams = this.validParams(e);

        if (!validParams.isSuccess()) {
            HttpUtil.write(400, validParams);
            return;
        }

        // 进行自定义的异常处理逻辑，例如记录日志、返回特定的错误信息等
        if (!"true".equals(environment.getProperty("leaf.debug"))) {
            SysLog.error("【系统异常-leaf.system.config.GlobalExceptionConfig】\n{}", SysLog.getException(e));
        } else {
            throw new RuntimeException(e);
        }

        HttpUtil.write(500, ApiResponse.error(ResponseMessage.SYSTEM_ERROR));
    }

    /**
     * 异常拦截器：Request method 'POST/GET' not supported
     *
     * @param ex 异常信息
     * @return 失败响应
     */
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String handleRequestMethodNotSupportedException(HttpRequestMethodNotSupportedException ex) {
        return ApiResponse.error("请求失败，可能是请求方式有误").toString();
    }

    /**
     * 异常拦截器：Content type 'XXX' not supported
     *
     * @param ex 异常信息
     * @return 失败响应
     */
    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String handleUnknownContentTypeException(HttpMediaTypeNotSupportedException ex) {
        return ApiResponse.error("请求失败，可能是Content-Type与参数不符合").toString();
    }

    // 参数错误

    /**
     * 处理 JSON 格式错误 / 类型不匹配（如String无法转为Date）
     * 场景：请求体JSON语法错误，或给int类型传了字符串
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiResponse> handleHttpMessageNotReadable(HttpMessageNotReadableException ex) {
        return buildResponse("请求参数格式错误，请检查JSON语法或字段类型 " + ex.getMessage());
    }

    /**
     * 处理 @RequestParam 或 @PathVariable 参数缺失
     * 场景：请求必须带参数却未传递
     */
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ApiResponse> handleMissingParams(MissingServletRequestParameterException ex) {
        String error = ex.getParameterName() + " 参数缺失";
        return buildResponse("缺少必要参数 " + error);
    }

    /**
     * 处理 @RequestParam 或 @PathVariable 参数类型转换失败
     * 场景：定义了 Long id，传参却为 "abc"
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiResponse> handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        String error = String.format("参数 '%s' 的值 '%s' 无法转换为需要的类型: %s",
                ex.getName(), ex.getValue(), ex.getRequiredType().getSimpleName());
        return buildResponse("参数类型不匹配 " + error);
    }

    // 统一封装返回结果的私有方法
    private ResponseEntity<ApiResponse> buildResponse(String message) {
        return new ResponseEntity<>(ApiResponse.error().message(message), HttpStatus.BAD_REQUEST);
    }

    /**
     * 验证请求参数
     *
     * @param e Exception
     * @return ApiResponse
     */
    private ApiResponse validParams(Exception e) {
        // JSON 参数类型错误
        if (e instanceof HttpMessageNotReadableException ex) {
            Throwable cause = ex.getMostSpecificCause();

            if (cause instanceof InvalidFormatException ife) {
                ife.getPath().forEach(item -> {
                    System.out.println(item.getFieldName() + " - " + item.getDescription());
                });
                JsonMappingException.Reference reference = ife.getPath().get(0);
                String field;

                if (reference != null) {
                    field = reference.getFieldName();
                } else {
                    field = "未知参数";
                }

                return ApiResponse.error("“" + field + "”参数类型错误");
            } else {
                return ApiResponse.error("请求参数格式错误");
            }
        }

        // Query、Path 参数类型错误
        if (e instanceof MethodArgumentTypeMismatchException ex) {
            return ApiResponse.error("“" + ex.getName() + "”参数类型错误");
        }

        // FormData、ModelAttribute 参数绑定错误
        if (e instanceof BindException ex) {
            System.out.println("type: " + 3);
            FieldError fieldError = ex.getBindingResult().getFieldError();

            if (fieldError != null) {
                if ("typeMismatch".equals(fieldError.getCode())) {
                    return ApiResponse.error("“" + fieldError.getField() + "”参数类型错误");
                }

                return ApiResponse.error("“" + fieldError.getField() + "”" + fieldError.getDefaultMessage());
            }
            return ApiResponse.error("请求参数错误");
        }
        return ApiResponse.success();
    }
}
