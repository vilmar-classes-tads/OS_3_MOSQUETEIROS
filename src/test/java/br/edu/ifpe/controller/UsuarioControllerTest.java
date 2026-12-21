package br.edu.ifpe.controller;

import br.edu.ifpe.dominio.Usuario;
import br.edu.ifpe.dominio.Usuario.Campus;
import br.edu.ifpe.dominio.Usuario.Titulacao;
import br.edu.ifpe.service.CadastroUsuarioService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Testa o UsuarioController isolado do service, usando Mockito.
 * O service é um "dublê" (mock): controlamos o que ele devolve e conferimos
 * que o controller o chamou corretamente.
 */
@ExtendWith(MockitoExtension.class)
class UsuarioControllerTest {

    private static final String[] AREA = {"Ciência da Computação"};
    private static final Titulacao[] TITULACAO = {Titulacao.DOUTORADO};

    @Mock
    private CadastroUsuarioService service;

    private String cadastrarViaController(UsuarioController controller, String cpf, String email) {
        return controller.cadastrarUsuario(cpf, "Vilmar Nepomuceno", null, email, "1234@Vsn",
                null, Campus.RECIFE, AREA, TITULACAO, null, null);
    }

    @Test
    @DisplayName("CT-15 - Mensagem de confirmação após o cadastro")
    void ct15_mensagemDeConfirmacaoAposCadastro() {
        // Arrange: o service "cadastra" com sucesso
        Usuario usuarioCriado = mock(Usuario.class);
        when(service.cadastrarUsuario(anyString(), anyString(), any(), anyString(), anyString(),
                any(), any(), any(), any(), any(), any())).thenReturn(usuarioCriado);
        UsuarioController controller = new UsuarioController(service);

        // Act
        String mensagem = cadastrarViaController(controller, "111.111.111-11", "vilmar@gmail.com");

        // Assert: o redirecionamento para o login é da tela; aqui validamos a mensagem
        assertTrue(mensagem.toLowerCase().contains("cadastrado com sucesso"),
                "Mensagem recebida: " + mensagem);
        verify(service).cadastrarUsuario("111.111.111-11", "Vilmar Nepomuceno", null,
                "vilmar@gmail.com", "1234@Vsn", null, Campus.RECIFE, AREA, TITULACAO, null, null);
    }

    @Test
    @DisplayName("CT-10/CT-11 - Mensagem de erro quando o service rejeita o cadastro")
    void mensagemDeErroQuandoServiceRejeita() {
        // Arrange: o service rejeita (ex.: CPF já cadastrado)
        when(service.cadastrarUsuario(anyString(), anyString(), any(), anyString(), anyString(),
                any(), any(), any(), any(), any(), any()))
                .thenThrow(new IllegalArgumentException("CPF já cadastrado."));
        UsuarioController controller = new UsuarioController(service);

        // Act
        String mensagem = cadastrarViaController(controller, "111.111.111-11", "maria@gmail.com");

        // Assert: o erro vira mensagem (não propaga exceção) e não diz "sucesso"
        assertEquals("Erro no cadastro: CPF já cadastrado.", mensagem);
        assertFalse(mensagem.toLowerCase().contains("sucesso"));
    }
}
