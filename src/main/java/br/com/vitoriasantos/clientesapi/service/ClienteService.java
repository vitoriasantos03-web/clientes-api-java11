package br.com.vitoriasantos.clientesapi.service;

import br.com.vitoriasantos.clientesapi.dto.ClienteRequest;
import br.com.vitoriasantos.clientesapi.dto.ClienteResponse;
import br.com.vitoriasantos.clientesapi.exception.EmailJaCadastradoException;
import br.com.vitoriasantos.clientesapi.exception.RecursoNaoEncontradoException;
import br.com.vitoriasantos.clientesapi.model.Cliente;
import br.com.vitoriasantos.clientesapi.repository.ClienteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ClienteService {

    private final ClienteRepository repository;

    public ClienteService(ClienteRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<ClienteResponse> listar() {
        return repository.findAll().stream()
                .map(ClienteResponse::new)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public ClienteResponse buscarPorId(Long id) {
        return new ClienteResponse(obterCliente(id));
    }

    @Transactional
    public ClienteResponse criar(ClienteRequest request) {
        String email = normalizarEmail(request.getEmail());
        if (repository.existsByEmailIgnoreCase(email)) {
            throw new EmailJaCadastradoException(email);
        }
        Cliente cliente = new Cliente(request.getNome().trim(), email, limpar(request.getTelefone()), request.ativoOuPadrao());
        return new ClienteResponse(repository.save(cliente));
    }

    @Transactional
    public ClienteResponse atualizar(Long id, ClienteRequest request) {
        Cliente cliente = obterCliente(id);
        String email = normalizarEmail(request.getEmail());
        repository.findByEmailIgnoreCase(email)
                .filter(outro -> !outro.getId().equals(id))
                .ifPresent(outro -> { throw new EmailJaCadastradoException(email); });
        cliente.atualizar(request.getNome().trim(), email, limpar(request.getTelefone()), request.ativoOuPadrao());
        return new ClienteResponse(repository.save(cliente));
    }

    @Transactional
    public void excluir(Long id) {
        Cliente cliente = obterCliente(id);
        repository.delete(cliente);
    }

    private Cliente obterCliente(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Cliente não encontrado: " + id));
    }

    private String normalizarEmail(String email) {
        return email.trim().toLowerCase();
    }

    private String limpar(String valor) {
        return valor == null || valor.trim().isEmpty() ? null : valor.trim();
    }
}
