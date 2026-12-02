package br.usp.poli.consorcio.dominio.valor;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ObjetosDeValorTest {

    @Test
    void valoresIguaisSaoIguais() {
        assertEquals(Valor.de(0.25), Valor.de(0.25));
        assertEquals(Valor.de(0.25).hashCode(), Valor.de(0.25).hashCode());
        assertEquals(new NumeroCota(7), new NumeroCota(7));
        assertEquals(Lance.de(0.1, 0.2), Lance.de(0.1, 0.2));
    }

    @Test
    void valorEhImutavel() {
        Valor original = Valor.de(0.5);
        Valor soma = original.mais(Valor.de(0.25));
        assertEquals(0.5, original.emFracao(), 0.0);
        assertEquals(0.75, soma.emFracao(), 1e-12);
    }

    @Test
    void valorRecusaNumeroInvalido() {
        assertThrows(IllegalArgumentException.class, () -> Valor.de(Double.NaN));
        assertThrows(IllegalArgumentException.class, () -> Valor.de(Double.POSITIVE_INFINITY));
    }

    @Test
    void valorUsaATolerancia() {
        assertFalse(Valor.de(1e-12).positivo());
        assertTrue(Valor.de(1e-6).positivo());
    }

    @Test
    void numeroDeCotaComecaEmUm() {
        assertThrows(IllegalArgumentException.class, () -> new NumeroCota(0));
    }

    @Test
    void perfilELanceNaoAceitamNegativo() {
        assertThrows(IllegalArgumentException.class, () -> new Perfil(0.2, -0.1));
        assertThrows(IllegalArgumentException.class, () -> Lance.de(-0.1, 0));
    }

    @Test
    void lanceTotalSomaAsDuasPartes() {
        assertEquals(0.45, Lance.de(0.15, 0.30).total(), 1e-12);
    }
}
