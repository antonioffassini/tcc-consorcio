package br.usp.poli.consorcio.dominio.assembleia;

import br.usp.poli.consorcio.apoio.Apoio;
import br.usp.poli.consorcio.dominio.grupo.Cota;
import br.usp.poli.consorcio.dominio.valor.Lance;
import br.usp.poli.consorcio.dominio.valor.Valor;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RegrasDeLanceTest {

    private final List<Cota> cotas = Apoio.cotas(5);

    @Test
    void payAsBidVenceOMaiorEnquantoOSaldoCobre() {
        // saldo 0,3: o lance de 80% vence (0,3 + 0,8 ≥ 1) e o saldo vira 0,1; o de 50% já não fecha
        List<Vencedor> v = new LancePayAsBid().apurar(Valor.de(0.3), Apoio.ofertasLivres(cotas, 0.5, 0.8, 0.2));
        assertEquals(1, v.size());
        assertEquals(cotas.get(1), v.get(0).getCota());
        assertEquals(0.8, v.get(0).getUsado().total(), 1e-12);
    }

    @Test
    void payAsBidDesempataPeloMenorNumero() {
        List<Vencedor> v = new LancePayAsBid().apurar(Valor.de(0.5), Apoio.ofertasLivres(cotas, 0.5, 0.5));
        assertEquals(cotas.get(0), v.get(0).getCota());
    }

    @Test
    void payAsBidSemSaldoNinguemVence() {
        assertTrue(new LancePayAsBid().apurar(Valor.ZERO, Apoio.ofertasLivres(cotas, 0.4, 0.3)).isEmpty());
    }

    @Test
    void payAsBidComLanceMinimo() {
        List<Vencedor> v = new LancePayAsBid(0.6).apurar(Valor.de(0.5), Apoio.ofertasLivres(cotas, 0.55, 0.3));
        assertTrue(v.isEmpty(), "0,55 está abaixo do mínimo de 0,60");
    }

    @Test
    void precoUniformeTodosPagamOPrimeiroRecusado() {
        // saldo 0,6. k = 1: preço = 2º lance = 0,5; custo líquido 0,5 ≤ 0,6. k = 2: preço = 0,3; 2 × 0,7 > 0,6.
        List<Vencedor> v = new LancePrecoUniforme().apurar(Valor.de(0.6), Apoio.ofertasLivres(cotas, 0.6, 0.5, 0.3, 0.1));
        assertEquals(1, v.size());
        assertEquals(cotas.get(0), v.get(0).getCota());
        assertEquals(0.6, v.get(0).getOfertado().total(), 1e-12);
        assertEquals(0.5, v.get(0).getUsado().total(), 1e-12);
    }

    @Test
    void precoUniformeComVariosVencedores() {
        // saldo 1,2 e lances 0,7, 0,7, 0,6: k = 2 com preço 0,6 → 2 × 0,4 = 0,8 ≤ 1,2; k = 3 com preço 0 → 3 > 1,2
        List<Vencedor> v = new LancePrecoUniforme().apurar(Valor.de(1.2), Apoio.ofertasLivres(cotas, 0.7, 0.7, 0.6));
        assertEquals(2, v.size());
        for (Vencedor x : v) {
            assertEquals(0.6, x.getUsado().total(), 1e-12);
        }
    }

    @Test
    void precoUniformeRespeitaOMinimo() {
        List<Vencedor> v = new LancePrecoUniforme(0.55).apurar(Valor.de(0.6), Apoio.ofertasLivres(cotas, 0.6, 0.5));
        assertEquals(1, v.size());
        assertEquals(0.55, v.get(0).getUsado().total(), 1e-12);
    }

    @Test
    void precoUniformeUsaDinheiroProprioAntesDoEmbutido() {
        List<OfertaDeLance> ofertas = new ArrayList<>();
        ofertas.add(new OfertaDeLance(cotas.get(0), Lance.de(0.2, 0.4)));
        ofertas.add(new OfertaDeLance(cotas.get(1), Lance.de(0.5, 0.0)));
        List<Vencedor> v = new LancePrecoUniforme().apurar(Valor.de(0.5), ofertas);
        assertEquals(1, v.size());
        assertEquals(0.2, v.get(0).getUsado().getLivre().emFracao(), 1e-12);
        assertEquals(0.3, v.get(0).getUsado().getEmbutido().emFracao(), 1e-12);
    }
}
