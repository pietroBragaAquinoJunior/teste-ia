package com.pietro.biblioteca.biblioteca;

import com.pietro.biblioteca.common.ConflitoException;
import com.pietro.biblioteca.emprestimo.EmprestimoRepository;
import com.pietro.biblioteca.livro.LivroRepository;
import com.pietro.biblioteca.usuario.Usuario;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class BibliotecaServiceTest {

    private BibliotecaRepository bibliotecaRepository;
    private BibliotecaService service;
    private Usuario dono;

    @BeforeEach
    void setUp() {
        bibliotecaRepository = mock(BibliotecaRepository.class);
        service = new BibliotecaService(
                bibliotecaRepository,
                mock(LivroRepository.class),
                mock(EmprestimoRepository.class)
        );
        dono = new Usuario("sub-dono", "dono@exemplo.com", "Dono");
    }

    @Test
    void naoCriaSegundaBiblioteca() {
        when(bibliotecaRepository.existsByDonoId(dono.getId())).thenReturn(true);

        assertThrows(ConflitoException.class,
                () -> service.criar(dono, new BibliotecaRequest("Outra", null, null)));
        verify(bibliotecaRepository, never()).save(any(Biblioteca.class));
    }

    @Test
    void usaPrazoPadraoDeQuatorzeDias() {
        when(bibliotecaRepository.existsByDonoId(dono.getId())).thenReturn(false);
        when(bibliotecaRepository.save(any(Biblioteca.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        BibliotecaResponse response = service.criar(dono, new BibliotecaRequest("Minha", null, null));

        assertEquals(14, response.prazoDias());
        assertEquals("Minha", response.nome());
    }
}
