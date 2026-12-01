package com.percy.cursos.exception;

// SEMANA 9: recurso duplicado → 409
public class ConflictException extends RuntimeException {

	public ConflictException(String message) {
		super(message);
	}

}
