package com.autobots.automanager.excecoes;

import java.util.Date;
import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class TratadorExcecao {

	@ExceptionHandler(VerificarNuloExecao.class)
	public ResponseEntity<Map<String, Object>> tratarRecursoNaoEncontrado(VerificarNuloExecao exception) {
		return construirResposta(HttpStatus.NOT_FOUND, exception.getMessage());
	}

	@ExceptionHandler(IllegalArgumentException.class)
	public ResponseEntity<Map<String, Object>> tratarRequisicaoInvalida(IllegalArgumentException exception) {
		return construirResposta(HttpStatus.BAD_REQUEST, exception.getMessage());
	}

	@ExceptionHandler(DataIntegrityViolationException.class)
	public ResponseEntity<Map<String, Object>> tratarConflitoDeDados(DataIntegrityViolationException exception) {
		return construirResposta(HttpStatus.CONFLICT, "Não foi possível concluir a operação por conflito de dados.");
	}

	@ExceptionHandler(Exception.class)
	public ResponseEntity<Map<String, Object>> tratarErroGenerico(Exception exception) {
		return construirResposta(HttpStatus.INTERNAL_SERVER_ERROR, "Ocorreu um erro interno na aplicação.");
	}

	private ResponseEntity<Map<String, Object>> construirResposta(HttpStatus status, String mensagem) {
		Map<String, Object> corpo = new LinkedHashMap<>();
		corpo.put("timestamp", new Date());
		corpo.put("status", status.value());
		corpo.put("erro", status.getReasonPhrase());
		corpo.put("mensagem", mensagem);
		return ResponseEntity.status(status).body(corpo);
	}
}
