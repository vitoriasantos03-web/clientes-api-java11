package br.com.vitoriasantos.clientesapi;

import br.com.vitoriasantos.clientesapi.dto.ClienteRequest;
import br.com.vitoriasantos.clientesapi.exception.EmailJaCadastradoException;
import br.com.vitoriasantos.clientesapi.model.Cliente;
import br.com.vitoriasantos.clientesapi.repository.ClienteRepository;
import br.com.vitoriasantos.clientesapi.service.ClienteService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ClienteServiceTest {

    @Mock
    private ClienteRepository repository;

    @InjectMocks
    private ClienteService service;

    @Test
    void deveNormalizarEmailAoCriar() {
        ClienteRequest request = new ClienteRequest();
        request.setNome("  Maria Silva  ");
        request.setEmail("  MARIA@EXEMPLO.COM  ");
        when(repository.existsByEmailIgnoreCase("maria@exemplo.com")).thenReturn(false);
        when(repository.save(any(Cliente.class))).thenAnswer(invocation -> invocation.getArgument(0));

        assertEquals("maria@exemplo.com", service.criar(request).getEmail());
        verify(repository).save(any(Cliente.class));
    }

    @Test
    void deveBloquearEmailDuplicado() {
        ClienteRequest request = new ClienteRequest();
        request.setNome("Maria Silva");
        request.setEmail("maria@exemplo.com");
        when(repository.existsByEmailIgnoreCase("maria@exemplo.com")).thenReturn(true);

        assertThrows(EmailJaCadastradoException.class, () -> service.criar(request));
    }
}
