package com.percy.cursos.exception;

// SEMANA 9: demasiados intentos de login → 429
public class TooManyAttemptsException extends RuntimeException {

	public TooManyAttemptsException(String message) {
		super(message);
	}

}
