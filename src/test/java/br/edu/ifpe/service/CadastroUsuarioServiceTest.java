package br.edu.ifpe.service;

import br.edu.ifpe.dominio.Perfil;
import br.edu.ifpe.dominio.Usuario;
import br.edu.ifpe.dominio.Usuario.Campus;
import br.edu.ifpe.dominio.Usuario.Sexo;
import br.edu.ifpe.dominio.Usuario.Titulacao;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.net.URL;
import java.net.URI;
import java.util.Base64;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Issue 0 - Cadastro de Usuários (CT-01 a CT-20).
 * Cada teste segue o padrão AAA (Arrange / Act / Assert).
 *
 * Observação: passos que dependem de tela (redirecionar, manter campos
 * preenchidos, "permanece na página") não existem nesta base de código, que só
 * tem regras de negócio. Nesses casos testamos o comportamento equivalente da
 * regra: a exceção lançada e o fato de NADA ter sido salvo.
 */
class CadastroUsuarioServiceTest {

    // Dados padrão dos casos de teste
    private static final String NOME = "Vilmar Nepomuceno";
    private static final String CPF = "111.111.111-11";
    private static final String EMAIL = "vilmar@gmail.com";
    private static final String SENHA = "1234@Vsn";
    private static final Campus CAMPUS = Campus.RECIFE;
    private static final String[] AREA = {"Ciência da Computação"};
    private static final Titulacao[] TITULACAO = {Titulacao.DOUTORADO};

    private CadastroUsuarioService service;

    @BeforeEach
    void setUp() {
        service = new CadastroUsuarioService();
        // A "base de dados" do service é uma lista estática compartilhada entre
        // instâncias; limpamos para que um teste não influencie o outro.
        service.listarUsuarios().clear();
    }

    /** Cadastra com os dados obrigatórios padrão, trocando só o que for informado. */
    private Usuario cadastrar(String nome, String cpf, String email, String senha,
                              Campus campus, String[] area, Titulacao[] titulacao) {
        return service.cadastrarUsuario(cpf, nome, null, email, senha, null,
                campus, area, titulacao, null, null);
    }

    private Usuario cadastrarValido() {
        return cadastrar(NOME, CPF, EMAIL, SENHA, CAMPUS, AREA, TITULACAO);
    }

    // ------------------------------------------------------------------
    // Cadastro com sucesso
    // ------------------------------------------------------------------

    @Test
    @DisplayName("CT-01 - Cadastro de servidor com dados válidos")
    void ct01_cadastroComDadosValidos() {
        // Arrange: dados obrigatórios (constantes)

        // Act
        Usuario usuario = cadastrarValido();

        // Assert
        assertNotNull(usuario);
        assertEquals(NOME, usuario.getNomeCompleto());
        assertEquals(CPF, usuario.getCPF());
        assertEquals(EMAIL, usuario.getEmail());
        assertEquals(CAMPUS, usuario.getCampus());
        assertArrayEquals(AREA, usuario.getAreaFormacao());
        assertArrayEquals(TITULACAO, usuario.getTitulacao());
        assertEquals(1, service.listarUsuarios().size());
    }

    @Test
    @DisplayName("CT-02 - Cadastro de servidor com campos opcionais preenchidos")
    void ct02_cadastroComCamposOpcionais() throws Exception {
        // Arrange
        URL lattes = URI.create("http://lattes.cnpq.br/0000000000000000").toURL();

        // Act
        Usuario usuario = service.cadastrarUsuario(CPF, NOME, "Vilmar", EMAIL, SENHA,
                "(81) 99999-0000", CAMPUS, AREA, TITULACAO, Sexo.MASCULINO, lattes);

        // Assert
        assertEquals("Vilmar", usuario.getNomeSocial());
        assertEquals(Sexo.MASCULINO, usuario.getSexo());
        assertEquals(lattes, usuario.getLattesUrl());
        assertEquals("(81) 99999-0000", usuario.getTelefone());
        assertEquals(1, service.listarUsuarios().size());
    }

    // ------------------------------------------------------------------
    // Campos obrigatórios (CT-03 a CT-09)
    // ------------------------------------------------------------------

    @Test
    @DisplayName("CT-03 - Tentativa de cadastro de servidor sem Nome")
    void ct03_semNome() {
        // Arrange + Act
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> cadastrar(null, CPF, EMAIL, SENHA, CAMPUS, AREA, TITULACAO));

        // Assert
        assertTrue(ex.getMessage().contains("Nome"));
        assertTrue(service.listarUsuarios().isEmpty(), "Não deve cadastrar");
    }

    @Test
    @DisplayName("CT-04 - Tentativa de cadastro de servidor sem CPF")
    void ct04_semCpf() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> cadastrar(NOME, null, EMAIL, SENHA, CAMPUS, AREA, TITULACAO));

        assertTrue(ex.getMessage().contains("CPF"));
        assertTrue(service.listarUsuarios().isEmpty(), "Não deve cadastrar");
    }

    @Test
    @DisplayName("CT-05 - Tentativa de cadastro de servidor sem E-mail")
    void ct05_semEmail() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> cadastrar(NOME, CPF, null, SENHA, CAMPUS, AREA, TITULACAO));

        assertTrue(ex.getMessage().contains("E-mail"));
        assertTrue(service.listarUsuarios().isEmpty(), "Não deve cadastrar");
    }

    @Test
    @DisplayName("CT-06 - Tentativa de cadastro de servidor sem Senha")
    void ct06_semSenha() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> cadastrar(NOME, CPF, EMAIL, null, CAMPUS, AREA, TITULACAO));

        assertTrue(ex.getMessage().contains("Senha"));
        assertTrue(service.listarUsuarios().isEmpty(), "Não deve cadastrar");
    }

    @Test
    @DisplayName("CT-07 - Tentativa de cadastro de servidor sem Campus")
    void ct07_semCampus() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> cadastrar(NOME, CPF, EMAIL, SENHA, null, AREA, TITULACAO));

        assertTrue(ex.getMessage().contains("Campus"));
        assertTrue(service.listarUsuarios().isEmpty(), "Não deve cadastrar");
    }

    @Test
    @DisplayName("CT-08 - Tentativa de cadastro de servidor sem Área de Formação")
    void ct08_semAreaDeFormacao() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> cadastrar(NOME, CPF, EMAIL, SENHA, CAMPUS, null, TITULACAO));

        assertTrue(ex.getMessage().contains("Área de formação"));
        assertTrue(service.listarUsuarios().isEmpty(), "Não deve cadastrar");
    }

    @Test
    @DisplayName("CT-09 - Tentativa de cadastro de servidor sem Titulação")
    void ct09_semTitulacao() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> cadastrar(NOME, CPF, EMAIL, SENHA, CAMPUS, AREA, null));

        assertTrue(ex.getMessage().contains("Titulação"));
        assertTrue(service.listarUsuarios().isEmpty(), "Não deve cadastrar");
    }

    // ------------------------------------------------------------------
    // Unicidade e regras da senha (CT-10 a CT-13)
    // ------------------------------------------------------------------

    @Test
    @DisplayName("CT-10 - Tentativa de cadastro de servidor com CPF já cadastrado")
    void ct10_cpfJaCadastrado() {
        // Arrange: já existe servidor com o CPF 111.111.111-11
        cadastrarValido();

        // Act: outra pessoa, mesmo CPF
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> cadastrar("Maria Souza", CPF, "maria@gmail.com", SENHA, CAMPUS,
                        new String[]{"Engenharia de Software"}, new Titulacao[]{Titulacao.MESTRADO}));

        // Assert
        assertTrue(ex.getMessage().contains("CPF já cadastrado"));
        assertEquals(1, service.listarUsuarios().size(), "Só o primeiro deve existir");
    }

    @Test
    @DisplayName("CT-11 - Tentativa de cadastro de servidor com e-mail já cadastrado")
    void ct11_emailJaCadastrado() {
        // Arrange
        cadastrarValido();

        // Act: outra pessoa, mesmo e-mail
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> cadastrar("Maria Souza", "222.222.222-22", EMAIL, SENHA, CAMPUS,
                        new String[]{"Engenharia de Software"}, new Titulacao[]{Titulacao.MESTRADO}));

        // Assert
        assertTrue(ex.getMessage().contains("E-mail já cadastrado"));
        assertEquals(1, service.listarUsuarios().size(), "Só o primeiro deve existir");
    }

    @Test
    @DisplayName("CT-12 - Tentativa de cadastro de servidor com senha inferior a 6 caracteres")
    void ct12_senhaCurta() {
        // Arrange: senha de 5 caracteres
        String senhaCurta = "12@Vs";

        // Act
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> cadastrar(NOME, CPF, EMAIL, senhaCurta, CAMPUS, AREA, TITULACAO));

        // Assert
        assertEquals(5, senhaCurta.length());
        assertTrue(ex.getMessage().contains("mínimo 6 caracteres"));
        assertTrue(service.listarUsuarios().isEmpty(), "Não deve cadastrar");
    }

    @Test
    @DisplayName("CT-13 - Armazenamento da senha em formato de hash")
    void ct13_senhaArmazenadaComoHash() throws Exception {
        // Act
        Usuario usuario = cadastrarValido();
        String armazenado = service.listarUsuarios().get(0).getSenha();

        // Assert 1: não é o texto original
        assertNotEquals(SENHA, armazenado);
        assertFalse(armazenado.contains(SENHA));

        // Assert 2: formato "salt:hash" em Base64
        String[] partes = armazenado.split(":");
        assertEquals(2, partes.length, "Formato esperado: salt:hash");
        byte[] salt = Base64.getDecoder().decode(partes[0]);
        byte[] hash = Base64.getDecoder().decode(partes[1]);
        assertEquals(16, salt.length);
        assertEquals(32, hash.length);

        // Assert 3: o hash realmente corresponde à senha original (PBKDF2)
        byte[] recalculado = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                .generateSecret(new PBEKeySpec(SENHA.toCharArray(), salt, 65536, 256))
                .getEncoded();
        assertArrayEquals(recalculado, hash);
        assertSame(usuario, service.listarUsuarios().get(0));
    }

    // ------------------------------------------------------------------
    // Perfis e opcionais (CT-14, CT-17, CT-20)
    // ------------------------------------------------------------------

    @Test
    @DisplayName("CT-14 - Atribuição automática de perfis após o cadastro")
    void ct14_perfisAutomaticos() {
        // Act
        Usuario usuario = cadastrarValido();

        // Assert
        assertEquals(2, usuario.getPerfis().size());
        assertTrue(usuario.getPerfis().contains(Perfil.ROLE_COORDENADOR));
        assertTrue(usuario.getPerfis().contains(Perfil.ROLE_AVALIADOR));
        assertFalse(usuario.getPerfis().contains(Perfil.ROLE_ADMIN));
    }

    @Test
    @DisplayName("CT-17 - Cadastro de servidor com a opção de sexo \"Outro\"")
    void ct17_sexoOutro() {
        // Act
        Usuario usuario = service.cadastrarUsuario(CPF, NOME, null, EMAIL, SENHA, null,
                CAMPUS, AREA, TITULACAO, Sexo.OUTRO, null);

        // Assert
        assertEquals(Sexo.OUTRO, usuario.getSexo());
        assertEquals(1, service.listarUsuarios().size());
    }

    @Test
    @DisplayName("CT-20 - Cadastro de servidor sem os campos opcionais")
    void ct20_semCamposOpcionais() {
        // Act: nome social, sexo, lattes e telefone não informados
        Usuario usuario = service.cadastrarUsuario(CPF, NOME, null, EMAIL, SENHA, null,
                CAMPUS, AREA, TITULACAO, null, null);

        // Assert
        assertNotNull(usuario);
        assertNull(usuario.getNomeSocial());
        assertNull(usuario.getSexo());
        assertNull(usuario.getLattesUrl());
        assertNull(usuario.getTelefone());
        assertEquals(1, service.listarUsuarios().size());
    }

    // ------------------------------------------------------------------
    // Validação de formato (CT-16, CT-18, CT-19)
    // OBS: o service atual NÃO valida o formato de CPF nem de e-mail.
    // Estes testes descrevem o comportamento esperado pelos casos de teste.
    // ------------------------------------------------------------------

    @Test
    @DisplayName("CT-16 - Dados não são salvos quando há erro de validação (CPF inválido)")
    void ct16_erroDeValidacaoNaoSalvaDados() {
        // Arrange: CPF com dígitos verificadores inválidos
        String cpfInvalido = "111.111.111-12";

        // Act
        assertThrows(IllegalArgumentException.class,
                () -> cadastrar(NOME, cpfInvalido, EMAIL, SENHA, CAMPUS, AREA, TITULACAO));

        // Assert: nada salvo. (Manter os campos preenchidos no formulário é
        // responsabilidade da tela e não pode ser testado nesta camada.)
        assertTrue(service.listarUsuarios().isEmpty(), "Não deve cadastrar");
    }

    @Test
    @DisplayName("CT-18 - CPF com dígitos verificadores inválidos (111.111.111-12)")
    void ct18_cpfComDigitosVerificadoresInvalidos() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> cadastrar(NOME, "111.111.111-12", EMAIL, SENHA, CAMPUS, AREA, TITULACAO));

        assertTrue(ex.getMessage().toLowerCase().contains("cpf"));
        assertTrue(service.listarUsuarios().isEmpty(), "Não deve cadastrar");
    }

    @Test
    @DisplayName("CT-18 - CPF com quantidade incorreta de dígitos (111.111.11)")
    void ct18_cpfComQuantidadeIncorretaDeDigitos() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> cadastrar(NOME, "111.111.11", EMAIL, SENHA, CAMPUS, AREA, TITULACAO));

        assertTrue(ex.getMessage().toLowerCase().contains("cpf"));
        assertTrue(service.listarUsuarios().isEmpty(), "Não deve cadastrar");
    }

    @Test
    @DisplayName("CT-19 - E-mail sem o caractere @ (vilmar.gmail.com)")
    void ct19_emailSemArroba() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> cadastrar(NOME, CPF, "vilmar.gmail.com", SENHA, CAMPUS, AREA, TITULACAO));

        assertTrue(ex.getMessage().toLowerCase().contains("e-mail"));
        assertTrue(service.listarUsuarios().isEmpty(), "Não deve cadastrar");
    }

    @Test
    @DisplayName("CT-19 - E-mail sem domínio (vilmar@)")
    void ct19_emailSemDominio() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> cadastrar(NOME, CPF, "vilmar@", SENHA, CAMPUS, AREA, TITULACAO));

        assertTrue(ex.getMessage().toLowerCase().contains("e-mail"));
        assertTrue(service.listarUsuarios().isEmpty(), "Não deve cadastrar");
    }
}
