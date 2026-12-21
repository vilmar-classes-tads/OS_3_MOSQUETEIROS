package br.edu.ifpe.service;

import br.edu.ifpe.dominio.Edital;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Issue 1 - Gerenciamento de Editais: cadastro (CT-21 a CT-31).
 * Cada teste segue o padrão AAA (Arrange / Act / Assert).
 *
 * Observação: mensagens de tela ("o edital foi cadastrado com sucesso", "não há
 * editais cadastrados") e o "permanece na página" não existem nesta base de
 * código. Testamos a regra equivalente: edital salvo/não salvo e exceção lançada.
 */
class EditalCadastroTest {

    // Dados padrão dos casos de teste
    private static final String TITULO = "Edital de Extensão 2026";
    private static final String NUMERO = "01";
    private static final int ANO = 2026;
    private static final LocalDate INI_SUB = LocalDate.of(2026, 3, 2);
    private static final LocalDate FIM_SUB = LocalDate.of(2026, 3, 31);
    private static final LocalDate INI_AVA = LocalDate.of(2026, 4, 1);
    private static final LocalDate FIM_AVA = LocalDate.of(2026, 4, 30);

    private EditalService service;

    @BeforeEach
    void setUp() {
        service = new EditalService(); // lista em memória nova a cada teste
    }

    private Edital editalValido() {
        return new Edital(TITULO, NUMERO, ANO, INI_SUB, FIM_SUB, INI_AVA, FIM_AVA);
    }

    // ------------------------------------------------------------------
    // Cadastro (CT-21 a CT-31)
    // ------------------------------------------------------------------

    @Test
    @DisplayName("CT-21 - Cadastro de edital com dados válidos")
    void ct21_cadastroComDadosValidos() {
        // Arrange
        Edital edital = editalValido();

        // Act
        Edital salvo = service.cadastrar(edital);

        // Assert
        assertNotNull(salvo.getId(), "Edital cadastrado deve receber um id");
        assertEquals(TITULO, salvo.getTitulo());
        assertEquals(NUMERO, salvo.getNumero());
        assertEquals(ANO, salvo.getAno());
        assertEquals(INI_SUB, salvo.getDataInicioSubmissao());
        assertEquals(FIM_SUB, salvo.getDataFimSubmissao());
        assertEquals(INI_AVA, salvo.getDataInicioAvaliacao());
        assertEquals(FIM_AVA, salvo.getDataFimAvaliacao());
        assertTrue(service.listar().contains(salvo), "Edital deve aparecer na listagem");
    }

    // CT-22, CT-23, CT-24: o código atual NÃO valida Título, Número e Ano.
    // Os testes descrevem o comportamento esperado pelos casos de teste.

    @Test
    @DisplayName("CT-22 - Tentativa de cadastro de edital sem Título")
    void ct22_semTitulo() {
        Edital edital = new Edital(null, NUMERO, ANO, INI_SUB, FIM_SUB, INI_AVA, FIM_AVA);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.cadastrar(edital));

        assertTrue(ex.getMessage().toLowerCase().contains("título")
                || ex.getMessage().toLowerCase().contains("titulo"));
        assertTrue(service.listar().isEmpty(), "Não deve cadastrar");
    }

    @Test
    @DisplayName("CT-23 - Tentativa de cadastro de edital sem Número")
    void ct23_semNumero() {
        Edital edital = new Edital(TITULO, null, ANO, INI_SUB, FIM_SUB, INI_AVA, FIM_AVA);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.cadastrar(edital));

        assertTrue(ex.getMessage().toLowerCase().contains("número")
                || ex.getMessage().toLowerCase().contains("numero"));
        assertTrue(service.listar().isEmpty(), "Não deve cadastrar");
    }

    @Test
    @DisplayName("CT-24 - Tentativa de cadastro de edital sem Ano")
    void ct24_semAno() {
        // Ano é "int": quando não informado, vale 0
        Edital edital = new Edital(TITULO, NUMERO, 0, INI_SUB, FIM_SUB, INI_AVA, FIM_AVA);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.cadastrar(edital));

        assertTrue(ex.getMessage().toLowerCase().contains("ano"));
        assertTrue(service.listar().isEmpty(), "Não deve cadastrar");
    }

    @Test
    @DisplayName("CT-25 - Tentativa de cadastro de edital sem Início da submissão")
    void ct25_semInicioSubmissao() {
        Edital edital = new Edital(TITULO, NUMERO, ANO, null, FIM_SUB, INI_AVA, FIM_AVA);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.cadastrar(edital));

        assertTrue(ex.getMessage().contains("obrigatorias"));
        assertTrue(service.listar().isEmpty(), "Não deve cadastrar");
    }

    @Test
    @DisplayName("CT-26 - Tentativa de cadastro de edital sem Fim da submissão")
    void ct26_semFimSubmissao() {
        Edital edital = new Edital(TITULO, NUMERO, ANO, INI_SUB, null, INI_AVA, FIM_AVA);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.cadastrar(edital));

        assertTrue(ex.getMessage().contains("obrigatorias"));
        assertTrue(service.listar().isEmpty(), "Não deve cadastrar");
    }

    @Test
    @DisplayName("CT-27 - Tentativa de cadastro de edital sem Início da avaliação")
    void ct27_semInicioAvaliacao() {
        Edital edital = new Edital(TITULO, NUMERO, ANO, INI_SUB, FIM_SUB, null, FIM_AVA);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.cadastrar(edital));

        assertTrue(ex.getMessage().contains("obrigatorias"));
        assertTrue(service.listar().isEmpty(), "Não deve cadastrar");
    }

    @Test
    @DisplayName("CT-28 - Tentativa de cadastro de edital sem Fim da avaliação")
    void ct28_semFimAvaliacao() {
        Edital edital = new Edital(TITULO, NUMERO, ANO, INI_SUB, FIM_SUB, INI_AVA, null);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.cadastrar(edital));

        assertTrue(ex.getMessage().contains("obrigatorias"));
        assertTrue(service.listar().isEmpty(), "Não deve cadastrar");
    }

    @Test
    @DisplayName("CT-29 - Tentativa de cadastro de edital com início da submissão posterior ao fim")
    void ct29_inicioSubmissaoPosteriorAoFim() {
        // Arrange: início 31/03 e fim 02/03
        Edital edital = new Edital(TITULO, NUMERO, ANO,
                LocalDate.of(2026, 3, 31), LocalDate.of(2026, 3, 2), INI_AVA, FIM_AVA);

        // Act
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.cadastrar(edital));

        // Assert
        assertTrue(ex.getMessage().contains("submissao"));
        assertTrue(service.listar().isEmpty(), "Não deve cadastrar");
    }

    @Test
    @DisplayName("CT-30 - Tentativa de cadastro de edital com início da avaliação posterior ao fim")
    void ct30_inicioAvaliacaoPosteriorAoFim() {
        // Arrange: início 30/04 e fim 01/04
        Edital edital = new Edital(TITULO, NUMERO, ANO, INI_SUB, FIM_SUB,
                LocalDate.of(2026, 4, 30), LocalDate.of(2026, 4, 1));

        // Act
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.cadastrar(edital));

        // Assert
        assertTrue(ex.getMessage().contains("avaliacao"));
        assertTrue(service.listar().isEmpty(), "Não deve cadastrar");
    }

    @Test
    @DisplayName("CT-31 - Cadastro de edital com períodos de datas iguais")
    void ct31_periodosComDatasIguais() {
        // Arrange: períodos de um único dia
        LocalDate diaSubmissao = LocalDate.of(2026, 3, 2);
        LocalDate diaAvaliacao = LocalDate.of(2026, 4, 1);
        Edital edital = new Edital(TITULO, NUMERO, ANO,
                diaSubmissao, diaSubmissao, diaAvaliacao, diaAvaliacao);

        // Act
        Edital salvo = service.cadastrar(edital);

        // Assert
        assertNotNull(salvo.getId());
        assertEquals(1, service.listar().size());
    }
}
