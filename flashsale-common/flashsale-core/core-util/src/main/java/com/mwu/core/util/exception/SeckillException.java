package com.mwu.core.util.exception;

import java.io.Serial;

/**
 *
 * 
 * 
 */
public class SeckillException extends RuntimeException {
	@Serial
	private static final long serialVersionUID = -8181529577964661145L;

	public SeckillException(String message, Throwable cause) {
		super(message, cause);
	}

	public SeckillException(String message) {
		super(message);
	}
}
