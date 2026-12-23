package br.com.vitoriasantos.clientesapi.exception;

public class EmailJaCadastradoException extends RuntimeException {
    public EmailJaCadastradoException(String email) {
        super("Já existe cliente cadastrado com o email: " + email);
    }
}
