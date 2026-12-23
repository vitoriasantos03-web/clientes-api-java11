package br.com.vitoriasantos.clientesapi.dto;

import br.com.vitoriasantos.clientesapi.model.Cliente;

public class ClienteResponse {
    private final Long id;
    private final String nome;
    private final String email;
    private final String telefone;
    private final boolean ativo;

    public ClienteResponse(Cliente cliente) {
        this.id = cliente.getId();
        this.nome = cliente.getNome();
        this.email = cliente.getEmail();
        this.telefone = cliente.getTelefone();
        this.ativo = cliente.isAtivo();
    }

    public Long getId() { return id; }
    public String getNome() { return nome; }
    public String getEmail() { return email; }
    public String getTelefone() { return telefone; }
    public boolean isAtivo() { return ativo; }
}
