package com.biblioteca.escola.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;

import com.biblioteca.escola.domain.Leitor;
import com.biblioteca.escola.domain.Livro;
import com.biblioteca.escola.dto.EmprestimoRequest;
import com.biblioteca.escola.exception.RegraNegocioException;
import com.biblioteca.escola.repository.EmprestimoRepository;
import com.biblioteca.escola.repository.UsuarioRepository;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class EmprestimoServiceTest {

    @Mock EmprestimoRepository emprestimoRepository;
    @Mock UsuarioRepository usuarioRepository;
    @Mock LivroService livroService;
    @Mock LeitorService leitorService;
    @Mock ConfiguracaoService configuracaoService;

    @InjectMocks EmprestimoService service;

    private Livro livro;
    private Leitor leitor;

    @BeforeEach
    void setUp() {
        livro = Livro.builder().id(1L).titulo("Dom Casmurro").autor("Machado")
                .quantidadeTotal(2).quantidadeDisponivel(2).build();
        leitor = Leitor.builder().id(9L).nome("Ana").matricula("2024001").ativo(true).build();

        lenient().when(livroService.buscar(1L)).thenReturn(livro);
        lenient().when(leitorService.buscar(9L)).thenReturn(leitor);
        lenient().when(configuracaoService.getInt(eq(ConfiguracaoChave.DIAS_PRAZO_DEVOLUCAO), anyInt())).thenReturn(14);
        lenient().when(configuracaoService.getInt(eq(ConfiguracaoChave.MAX_EMPRESTIMOS_POR_LEITOR), anyInt())).thenReturn(3);
        lenient().when(configuracaoService.getBoolean(anyString(), anyBoolean())).thenReturn(true);
    }

    @Test
    void registra_emprestimo_calculando_prazo_padrao() {
        when(emprestimoRepository.countByLeitorIdAndDataDevolucaoRealIsNull(9L)).thenReturn(0L);
        when(emprestimoRepository.existeAtrasoParaLeitor(eq(9L), any())).thenReturn(false);
        when(emprestimoRepository.save(any())).thenAnswer(inv -> {
            var e = (com.biblioteca.escola.domain.Emprestimo) inv.getArgument(0);
            e.setId(100L);
            return e;
        });

        var resp = service.registrar(new EmprestimoRequest(1L, 9L, null, null), null);

        assertThat(resp.dataPrevistaDevolucao()).isEqualTo(LocalDate.now().plusDays(14));
        assertThat(resp.status()).isEqualTo("EMPRESTADO");
    }

    @Test
    void bloqueia_quando_leitor_atinge_limite_de_emprestimos() {
        when(emprestimoRepository.countByLeitorIdAndDataDevolucaoRealIsNull(9L)).thenReturn(3L);

        assertThatThrownBy(() -> service.registrar(new EmprestimoRequest(1L, 9L, null, null), null))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("limite");
    }

    @Test
    void bloqueia_quando_leitor_tem_atraso() {
        when(emprestimoRepository.countByLeitorIdAndDataDevolucaoRealIsNull(9L)).thenReturn(0L);
        when(emprestimoRepository.existeAtrasoParaLeitor(eq(9L), any())).thenReturn(true);

        assertThatThrownBy(() -> service.registrar(new EmprestimoRequest(1L, 9L, null, null), null))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("atraso");
    }
}
