package com.createbox.exception;

/**
 * 可提示给用户的业务异常，例如日期顺序错误。
 */
public class BusinessException extends RuntimeException {

    public BusinessException(String message) {
        super(message);
    }
}

