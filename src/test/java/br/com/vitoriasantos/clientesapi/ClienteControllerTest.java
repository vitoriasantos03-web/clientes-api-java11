package br.com.vitoriasantos.clientesapi;

import br.com.vitoriasantos.clientesapi.repository.ClienteRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ClienteControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ClienteRepository repository;

    @BeforeEach
    void limparBanco() {
        repository.deleteAll();
    }

    @Test
    void deveCriarClienteERetornar201ComLocation() throws Exception {
        mockMvc.perform(post("/api/clientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Maria Silva\",\"email\":\"MARIA@EXEMPLO.COM\",\"telefone\":\"82999990000\"}"))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.nome", is("Maria Silva")))
                .andExpect(jsonPath("$.email", is("maria@exemplo.com")))
                .andExpect(jsonPath("$.ativo", is(true)));
    }

    @Test
    void deveListarEBuscarClientePorId() throws Exception {
        String location = criarCliente("João Souza", "joao@exemplo.com");

        mockMvc.perform(get("/api/clientes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].email", is("joao@exemplo.com")));

        mockMvc.perform(get(location))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome", is("João Souza")));
    }

    @Test
    void deveAtualizarCliente() throws Exception {
        String location = criarCliente("Ana Lima", "ana@exemplo.com");

        mockMvc.perform(put(location)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Ana Lima Santos\",\"email\":\"ana.santos@exemplo.com\",\"telefone\":\"82988887777\",\"ativo\":false}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome", is("Ana Lima Santos")))
                .andExpect(jsonPath("$.email", is("ana.santos@exemplo.com")))
                .andExpect(jsonPath("$.ativo", is(false)));
    }

    @Test
    void deveExcluirClienteERetornar204() throws Exception {
        String location = criarCliente("Carlos Melo", "carlos@exemplo.com");

        mockMvc.perform(delete(location))
                .andExpect(status().isNoContent());

        mockMvc.perform(get(location))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status", is(404)));
    }

    @Test
    void deveRetornar404ConsistenteQuandoClienteNaoExiste() throws Exception {
        mockMvc.perform(get("/api/clientes/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status", is(404)))
                .andExpect(jsonPath("$.erro", is("Not Found")))
                .andExpect(jsonPath("$.mensagem", is("Cliente não encontrado: 999")))
                .andExpect(jsonPath("$.caminho", is("/api/clientes/999")));
    }

    @Test
    void deveRetornar400QuandoDadosSaoInvalidos() throws Exception {
        mockMvc.perform(post("/api/clientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"\",\"email\":\"email-invalido\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)))
                .andExpect(jsonPath("$.mensagem", is("Dados inválidos")))
                .andExpect(jsonPath("$.detalhes", hasSize(2)));
    }

    @Test
    void deveRetornar409QuandoEmailJaExiste() throws Exception {
        criarCliente("Paula Reis", "paula@exemplo.com");

        mockMvc.perform(post("/api/clientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Outra Paula\",\"email\":\"PAULA@EXEMPLO.COM\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status", is(409)));
    }

    @Test
    void deveRetornar400QuandoJsonEstaMalformado() throws Exception {
        mockMvc.perform(post("/api/clientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{nome:"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)))
                .andExpect(jsonPath("$.mensagem", is("JSON inválido ou malformado")));
    }

    private String criarCliente(String nome, String email) throws Exception {
        return mockMvc.perform(post("/api/clientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"" + nome + "\",\"email\":\"" + email + "\"}"))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getHeader("Location");
    }
}
