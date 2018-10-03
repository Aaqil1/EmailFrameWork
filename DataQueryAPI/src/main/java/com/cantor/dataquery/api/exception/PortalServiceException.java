package com.cantor.dataquery.api.exception;

import java.io.PrintStream;
import java.io.PrintWriter;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class PortalServiceException extends Exception {

	private static final long serialVersionUID = -2169400381748250357L;

	Throwable cause;

	public PortalServiceException(String msg) {
		super(msg);
	}

	public PortalServiceException(String msg, Throwable cause) {
		super(msg);
		this.cause = cause;
	}

	@Override
	public void printStackTrace() {
		super.printStackTrace();
		if (cause != null) {
			log.info("caused by : ");
			cause.printStackTrace();
		}
	}

	@Override
	public void printStackTrace(PrintStream s) {
		super.printStackTrace(s);
		if (cause != null) {
			log.info("caused by : ");
			cause.printStackTrace(s);
		}
	}

	@Override
	public void printStackTrace(PrintWriter s) {
		super.printStackTrace(s);
		if (cause != null) {
			log.info("caused by : ");
			cause.printStackTrace(s);
		}
	}

	@Override
	public String getMessage() {
		return super.getMessage();
	}
}
