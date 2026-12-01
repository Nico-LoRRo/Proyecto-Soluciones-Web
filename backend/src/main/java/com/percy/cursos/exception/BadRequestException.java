package com.percy.cursos.exception;

// Dato de entrada inválido detectado en el Service (regla de negocio) → 400
public class BadRequestException extends RuntimeException {

	public BadRequestException(String message) {
		super(message);
	}

}
