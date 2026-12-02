package br.usp.poli.consorcio.dominio.grupo;

import br.usp.poli.consorcio.dominio.evento.Canal;
import br.usp.poli.consorcio.dominio.valor.Lance;
import br.usp.poli.consorcio.dominio.valor.NumeroCota;
import br.usp.poli.consorcio.dominio.valor.Perfil;
import br.usp.poli.consorcio.dominio.valor.Valor;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Invariantes do Fundo (I1, I2) e ciclo de vida da Cota (State; I5 a I8). */
class FundoECotaTest {

    private Cota novaCota() {
        return new Cota(new NumeroCota(1), new Perfil(0.2, 0.1), 1, Valor.de(0.01));
    }

    @Test
    void fundoRecusaDebitoAcimaDoSaldo_I1() {
        Fundo fundo = new Fundo();
        fundo.creditar(Valor.de(0.5));
        assertThrows(RegraDeNegocioViolada.class, () -> fundo.debitar(Valor.de(0.6)));
        assertEquals(0.5, fundo.getSaldo().emFracao(), 0.0);
    }

    @Test
    void fundoConservaODinheiro_I2() {
        Fundo fundo = new Fundo();
        fundo.creditar(Valor.de(1.2));
        fundo.debitar(Valor.de(1.0));
        fundo.creditar(Valor.de(0.3));
        assertTrue(fundo.conservacaoFecha());
        assertEquals(1.5, fundo.getEntradas().emFracao(), 1e-12);
        assertEquals(1.0, fundo.getSaidas().emFracao(), 1e-12);
    }

    @Test
    void cotaPagaParcelaLimitadaAoSaldo() {
        Cota cota = new Cota(new NumeroCota(1), new Perfil(0.2, 0.1), 1, Valor.de(0.4));
        cota.pagarParcela();
        cota.pagarParcela();
        Valor ultima = cota.pagarParcela();
        assertEquals(0.2, ultima.emFracao(), 1e-12);
        assertEquals(1.0, cota.getPago().emFracao(), 1e-12);
        assertFalse(cota.pagaNesteMes());
    }

    @Test
    void cotaNaoEhContempladaDuasVezes_I7() {
        Cota cota = novaCota();
        cota.contemplarPorSorteio(3);
        assertThrows(RegraDeNegocioViolada.class, () -> cota.contemplarPorSorteio(4));
        assertThrows(RegraDeNegocioViolada.class, () -> cota.contemplarPorLance(4, Lance.de(0.1, 0)));
        assertEquals(3, cota.espera());
        assertEquals(Canal.SORTEIO, cota.getCanalDeContemplacao());
    }

    @Test
    void lanceAntecipaParcelas() {
        Cota cota = novaCota();
        cota.pagarParcela();
        cota.contemplarPorLance(1, Lance.de(0.2, 0.1));
        assertEquals(1.0 - 0.01 - 0.3, cota.getDevedor().emFracao(), 1e-12);
        assertEquals(0.01 + 0.2, cota.getPago().emFracao(), 1e-12); // embutido não é dinheiro pago
        assertTrue(cota.getSituacao().pagaParcela()); // contemplada continua pagando
    }

    @Test
    void cicloDeInadimplenciaExclusaoERestituicao() {
        Cota cota = novaCota();
        cota.pagarParcela();
        cota.deixarDePagar(2);
        assertTrue(cota.getSituacao().emAtraso());
        assertFalse(cota.getSituacao().concorreAoSorteio());
        assertFalse(cota.pagaNesteMes());

        cota.excluir(5);
        assertTrue(cota.getSituacao().concorreComoExcluida());
        assertFalse(cota.getSituacao().podeDarLance());
        assertEquals(0.01, cota.getSituacao().custoDeContemplacao(cota).emFracao(), 1e-12);

        cota.restituirPorSorteio(9);
        assertFalse(cota.getSituacao().concorreAoSorteio());
        assertThrows(RegraDeNegocioViolada.class, () -> cota.restituirPorSorteio(10)); // I8
    }

    @Test
    void contempladaNaoEhExcluida() {
        Cota cota = novaCota();
        cota.contemplarPorSorteio(1);
        assertThrows(RegraDeNegocioViolada.class, () -> cota.excluir(2));
    }
}
