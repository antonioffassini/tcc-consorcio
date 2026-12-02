package br.usp.poli.consorcio.dominio.assembleia;

import br.usp.poli.consorcio.adaptador.aleatorio.GeradorSplittable;
import br.usp.poli.consorcio.apoio.Apoio;
import br.usp.poli.consorcio.apoio.GeradorRoteirizado;
import br.usp.poli.consorcio.dominio.aleatorio.GeradorAleatorio;
import br.usp.poli.consorcio.dominio.cobranca.RiscoPorIdade;
import br.usp.poli.consorcio.dominio.grupo.Cota;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SorteioTest {

    private final List<Cota> cotas = Apoio.cotas(5);

    @Test
    void sorteioUniformeDaAMesmaChanceATodos() {
        GeradorAleatorio rng = new GeradorSplittable(11);
        int[] vezes = new int[5];
        int n = 100_000;
        SorteioUniforme sorteio = new SorteioUniforme();
        for (int i = 0; i < n; i++) {
            vezes[sorteio.sortear(cotas, 1, rng).getNumero().comoInteiro() - 1]++;
        }
        for (int v : vezes) {
            assertEquals(0.2, v / (double) n, 0.01);
        }
    }

    @Test
    void sorteioPonderadoCalculaOPesoPelaEspera() {
        SorteioPonderado ponderado = new SorteioPonderado(1.0, 1.0);
        // cota fundadora (entrada 1) na assembleia 4: peso = 1 + 3
        assertEquals(4.0, ponderado.peso(cotas.get(0), 4), 1e-12);
        assertEquals(1.0, new SorteioPonderado(1.0, 0.0).peso(cotas.get(0), 4), 1e-12);
    }

    @Test
    void sorteioPonderadoEscolhePeloAcumulado() {
        SorteioPonderado ponderado = new SorteioPonderado(1.0, 1.0);
        assertEquals(cotas.get(0), ponderado.sortear(cotas, 2, new GeradorRoteirizado(0.0)));
        assertEquals(cotas.get(4), ponderado.sortear(cotas, 2, new GeradorRoteirizado(0.999)));
    }

    @Test
    void riscoPorIdadeEscolheAFaixaCerta() {
        RiscoPorIdade risco = new RiscoPorIdade(new double[] {0.1, 0.5, 10}, new double[] {0.03, 0.02, 0.01});
        assertEquals(0.03, risco.risco(10, 100), 0.0);  // idade 0,10: ainda na 1ª faixa (corte ≥ idade)
        assertEquals(0.02, risco.risco(11, 100), 0.0);
        assertEquals(0.01, risco.risco(100, 100), 0.0);
    }
}
