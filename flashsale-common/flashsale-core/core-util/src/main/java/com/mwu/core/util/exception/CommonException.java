package com.mwu.core.util.exception;

/**
 * 自定义普通异常
 * 
 */
public class CommonException extends RuntimeException {

	public CommonException(String message, Throwable cause) {
		super(message, cause);
	}

	public CommonException(String message) {
		super(message);
	}

}
