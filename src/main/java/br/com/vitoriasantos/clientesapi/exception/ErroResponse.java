package br.com.vitoriasantos.clientesapi.exception;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

public class ErroResponse {
    private final LocalDateTime timestamp;
    private final int status;
    private final String erro;
    private final String mensagem;
    private final String caminho;
    private final List<String> detalhes;

    public ErroResponse(int status, String erro, String mensagem, String caminho, List<String> detalhes) {
        this.timestamp = LocalDateTime.now();
        this.status = status;
        this.erro = erro;
        this.mensagem = mensagem;
        this.caminho = caminho;
        this.detalhes = detalhes == null ? Collections.emptyList() : detalhes;
    }

    public LocalDateTime getTimestamp() { return timestamp; }
    public int getStatus() { return status; }
    public String getErro() { return erro; }
    public String getMensagem() { return mensagem; }
    public String getCaminho() { return caminho; }
    public List<String> getDetalhes() { return detalhes; }
}
