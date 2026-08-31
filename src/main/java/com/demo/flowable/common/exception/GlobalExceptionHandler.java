package com.demo.flowable.common.exception;

import com.demo.flowable.common.result.R;
import com.demo.flowable.common.result.ResultCode;
import lombok.extern.slf4j.Slf4j;
import org.flowable.common.engine.api.FlowableException;
import org.flowable.common.engine.api.FlowableObjectNotFoundException;
import org.flowable.common.engine.api.FlowableOptimisticLockingException;
import org.springframework.http.HttpStatus;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.resource.NoResourceFoundException;

/**
 * 全局异常处理。
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /** 业务异常 */
    @ExceptionHandler(BusinessException.class)
    public R<Void> handleBusiness(BusinessException e) {
        log.warn("业务异常: {}", e.getMessage());
        return R.fail(e.getCode(), e.getMessage());
    }

    /** 参数校验异常（@RequestBody + @Valid） */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public R<Void> handleValid(MethodArgumentNotValidException e) {
        String msg = firstFieldError(e.getBindingResult().getFieldErrors());
        return R.fail(ResultCode.PARAM_ERROR, msg);
    }

    /** 参数绑定异常（@ModelAttribute + @Valid） */
    @ExceptionHandler(BindException.class)
    public R<Void> handleBind(BindException e) {
        String msg = firstFieldError(e.getBindingResult().getFieldErrors());
        return R.fail(ResultCode.PARAM_ERROR, msg);
    }

    /** Flowable 乐观锁冲突 */
    @ExceptionHandler(FlowableOptimisticLockingException.class)
    public R<Void> handleOptimisticLock(FlowableOptimisticLockingException e) {
        log.warn("流程并发冲突: {}", e.getMessage());
        return R.fail(ResultCode.BUSINESS_ERROR, "操作冲突，请刷新后重试");
    }

    /** Flowable 对象不存在 */
    @ExceptionHandler(FlowableObjectNotFoundException.class)
    public R<Void> handleFlowableNotFound(FlowableObjectNotFoundException e) {
        return R.fail(ResultCode.NOT_FOUND, e.getMessage());
    }

    /** Flowable 其它异常 */
    @ExceptionHandler(FlowableException.class)
    public R<Void> handleFlowable(FlowableException e) {
        log.error("Flowable 引擎异常", e);
        return R.fail(ResultCode.BUSINESS_ERROR, e.getMessage());
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    @ResponseStatus(HttpStatus.METHOD_NOT_ALLOWED)
    public R<Void> handleMethod(HttpRequestMethodNotSupportedException e) {
        return R.fail(ResultCode.METHOD_NOT_ALLOWED);
    }

    /** 静态资源不存在（避免 404 被当成系统错误） */
    @ExceptionHandler(NoResourceFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public R<Void> handleNoResource(NoResourceFoundException e) {
        return R.fail(ResultCode.NOT_FOUND, "资源不存在");
    }

    /** 兜底异常 */
    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public R<Void> handleException(Exception e) {
        log.error("系统异常", e);
        return R.fail(ResultCode.SYSTEM_ERROR);
    }

    private String firstFieldError(java.util.List<FieldError> errors) {
        if (errors == null || errors.isEmpty()) {
            return ResultCode.PARAM_ERROR.getMsg();
        }
        FieldError fe = errors.get(0);
        return fe.getField() + " " + fe.getDefaultMessage();
    }
}
