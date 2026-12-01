package com.percy.cursos.exception;

// Recurso por id inexistente → 404
public class ResourceNotFoundException extends RuntimeException {

	public ResourceNotFoundException(String message) {
		super(message);
	}

}
