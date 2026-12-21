package br.edu.ifpe.service;

import br.edu.ifpe.dominio.Edital;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Issue 1 - Gerenciamento de Editais: listagem e edição (CT-32 a CT-37).
 * Cada teste segue o padrão AAA (Arrange / Act / Assert).
 *
 * Observação: mensagens de tela ("o edital foi cadastrado com sucesso", "não há
 * editais cadastrados") e o "permanece na página" não existem nesta base de
 * código. Testamos a regra equivalente: edital salvo/não salvo e exceção lançada.
 */
class EditalListagemEdicaoTest {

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
    // Listagem (CT-32, CT-33)
    // ------------------------------------------------------------------

    @Test
    @DisplayName("CT-32 - Listagem de editais cadastrados na área administrativa")
    void ct32_listagemComEditais() {
        // Arrange
        service.cadastrar(editalValido());

        // Act
        List<Edital> editais = service.listar();

        // Assert: título, número, ano e períodos disponíveis para exibição
        assertEquals(1, editais.size());
        Edital e = editais.get(0);
        assertEquals(TITULO, e.getTitulo());
        assertEquals(NUMERO, e.getNumero());
        assertEquals(ANO, e.getAno());
        assertEquals(INI_SUB, e.getDataInicioSubmissao());
        assertEquals(FIM_SUB, e.getDataFimSubmissao());
        assertEquals(INI_AVA, e.getDataInicioAvaliacao());
        assertEquals(FIM_AVA, e.getDataFimAvaliacao());
    }

    @Test
    @DisplayName("CT-33 - Listagem de editais sem editais cadastrados")
    void ct33_listagemSemEditais() {
        // Arrange: nenhum edital cadastrado

        // Act
        List<Edital> editais = service.listar();

        // Assert: lista vazia (a mensagem "não há editais" é papel da tela)
        assertNotNull(editais);
        assertTrue(editais.isEmpty());
    }

    // ------------------------------------------------------------------
    // Edição (CT-34 a CT-36)
    // ------------------------------------------------------------------

    @Test
    @DisplayName("CT-34 - Edição de edital cadastrado")
    void ct34_edicaoDeEdital() {
        // Arrange
        Edital salvo = service.cadastrar(editalValido());
        Edital dados = new Edital("Edital de Extensão 2026 - Retificado", NUMERO, ANO,
                INI_SUB, FIM_SUB, INI_AVA, FIM_AVA);

        // Act
        Edital editado = service.editar(salvo.getId(), dados);

        // Assert
        assertEquals("Edital de Extensão 2026 - Retificado", editado.getTitulo());
        assertEquals(1, service.listar().size(), "Editar não deve duplicar o edital");
        assertEquals("Edital de Extensão 2026 - Retificado",
                service.listar().get(0).getTitulo());
    }

    @Test
    @DisplayName("CT-35 - Tentativa de edição de edital com período inválido")
    void ct35_edicaoComPeriodoInvalido() {
        // Arrange: fim da submissão (01/03) anterior ao início (02/03)
        Edital salvo = service.cadastrar(editalValido());
        Edital dados = new Edital(TITULO, NUMERO, ANO,
                INI_SUB, LocalDate.of(2026, 3, 1), INI_AVA, FIM_AVA);

        // Act
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.editar(salvo.getId(), dados));

        // Assert: erro de período de submissão e o edital original ficou intacto
        assertTrue(ex.getMessage().contains("submissao"));
        Edital atual = service.buscarPorId(salvo.getId());
        assertEquals(FIM_SUB, atual.getDataFimSubmissao());
    }

    @Test
    @DisplayName("CT-36 - Persistência das alterações de edital")
    void ct36_persistenciaDasAlteracoes() {
        // Arrange
        Edital salvo = service.cadastrar(editalValido());
        Long id = salvo.getId();
        Edital dados = new Edital("Edital de Extensão 2026 - Retificado", NUMERO, ANO,
                INI_SUB, FIM_SUB, INI_AVA, FIM_AVA);

        // Act
        service.editar(id, dados);

        // Assert: tanto buscando por id quanto pela listagem, o título novo permanece
        assertEquals("Edital de Extensão 2026 - Retificado", service.buscarPorId(id).getTitulo());
        assertEquals("Edital de Extensão 2026 - Retificado", service.listar().get(0).getTitulo());
    }

    // ------------------------------------------------------------------
    // Números distintos (CT-37)
    // ------------------------------------------------------------------

    @Test
    @DisplayName("CT-37 - Cadastro de editais com números distintos")
    void ct37_editaisComNumerosDistintos() {
        // Arrange
        Edital a = new Edital("Edital de Extensão 2026", "01", 2026,
                INI_SUB, FIM_SUB, INI_AVA, FIM_AVA);
        Edital b = new Edital("Edital de Extensão 2026 (2ª chamada)", "02", 2026,
                INI_SUB, FIM_SUB, INI_AVA, FIM_AVA);

        // Act
        Edital salvoA = service.cadastrar(a);
        Edital salvoB = service.cadastrar(b);
        List<Edital> editais = service.listar();

        // Assert
        assertEquals(2, editais.size());
        assertNotEquals(salvoA.getId(), salvoB.getId());
        assertEquals("01", editais.get(0).getNumero());
        assertEquals(2026, editais.get(0).getAno());
        assertEquals("02", editais.get(1).getNumero());
        assertEquals(2026, editais.get(1).getAno());
    }
}
