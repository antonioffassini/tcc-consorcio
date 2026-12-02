package br.usp.poli.consorcio.apoio;

import br.usp.poli.consorcio.adaptador.aleatorio.GeradorSplittable;
import br.usp.poli.consorcio.dominio.assembleia.CatalogoDeRegras;
import br.usp.poli.consorcio.dominio.assembleia.OfertaDeLance;
import br.usp.poli.consorcio.dominio.grupo.ConstrutorDeConfiguracao;
import br.usp.poli.consorcio.dominio.grupo.Cota;
import br.usp.poli.consorcio.dominio.grupo.Grupo;
import br.usp.poli.consorcio.dominio.valor.Lance;

import java.util.ArrayList;
import java.util.List;

/** Atalhos para montar cenários de teste. */
public final class Apoio {

    private Apoio() {
    }

    /** N cotas novas (não contempladas, devedor 1), de um grupo descartável. */
    public static List<Cota> cotas(int n) {
        Grupo grupo = Grupo.constituir("TESTE", new ConstrutorDeConfiguracao().cotas(n).prazo(10).construir(),
                CatalogoDeRegras.m0(), new GeradorSplittable(1));
        return grupo.getCotas();
    }

    /** Ofertas só com lance livre: a i-ésima cota oferta {@code livres[i]}. */
    public static List<OfertaDeLance> ofertasLivres(List<Cota> cotas, double... livres) {
        List<OfertaDeLance> ofertas = new ArrayList<>();
        for (int i = 0; i < livres.length; i++) {
            ofertas.add(new OfertaDeLance(cotas.get(i), Lance.de(livres[i], 0)));
        }
        return ofertas;
    }
}
