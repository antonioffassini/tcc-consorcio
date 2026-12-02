package br.usp.poli.consorcio.pesquisa;

import br.usp.poli.consorcio.dominio.evento.Canal;
import br.usp.poli.consorcio.dominio.evento.CotaContemplada;
import br.usp.poli.consorcio.dominio.evento.EventoDominio;
import br.usp.poli.consorcio.dominio.grupo.Cota;
import br.usp.poli.consorcio.dominio.grupo.Grupo;
import br.usp.poli.consorcio.dominio.grupo.ResultadoAssembleia;

import java.util.ArrayList;
import java.util.List;

/**
 * Uma réplica: o grupo simulado do início ao fim (ou até o horizonte), com as séries mensais
 * que a pesquisa usa. É a tradução do núcleo para a língua da Pesquisa (série, réplica,
 * momento): este contexto é "conformista" — aceita o modelo do núcleo como está e só o lê.
 */
public class ResultadoSimulacao {

    private final long semente;
    private final int horizonte;
    private final int[] contemplacoesPorSorteio;
    private final int[] contemplacoesPorLance;
    private final int[] restituicoes;
    private final int[] ativas;
    private final double[] saldo;
    private final boolean[] sorteioNaoRealizado;
    private double lancesLivres = 0;
    private double lancesEmbutidos = 0;
    private Grupo grupo;

    ResultadoSimulacao(long semente, int horizonte) {
        this.semente = semente;
        this.horizonte = horizonte;
        this.contemplacoesPorSorteio = new int[horizonte];
        this.contemplacoesPorLance = new int[horizonte];
        this.restituicoes = new int[horizonte];
        this.ativas = new int[horizonte];
        this.saldo = new double[horizonte];
        this.sorteioNaoRealizado = new boolean[horizonte];
    }

    void registrar(ResultadoAssembleia r) {
        int i = r.getAssembleia() - 1;
        contemplacoesPorSorteio[i] = r.getContemplacoesPorSorteio();
        contemplacoesPorLance[i] = r.getContemplacoesPorLance();
        restituicoes[i] = r.getRestituicoes();
        ativas[i] = r.getAtivas();
        saldo[i] = r.getSaldo().emFracao();
        sorteioNaoRealizado[i] = r.isSorteioNaoRealizado();
        for (EventoDominio evento : r.getEventos()) {
            if (evento instanceof CotaContemplada) {
                CotaContemplada c = (CotaContemplada) evento;
                if (c.getCanal() == Canal.LANCE) {
                    lancesLivres += c.getLance().getLivre().emFracao();
                    lancesEmbutidos += c.getLance().getEmbutido().emFracao();
                }
            }
        }
    }

    void concluir(Grupo grupo) {
        this.grupo = grupo;
    }

    /** Espera (em assembleias) de cada cota contemplada, incluindo as que entraram por recolocação. */
    public List<Integer> esperas() {
        List<Integer> lista = new ArrayList<>();
        for (Cota cota : grupo.getCotas()) {
            if (cota.foiContemplada()) {
                lista.add(cota.espera());
            }
        }
        return lista;
    }

    public long getSemente() {
        return semente;
    }

    public int getHorizonte() {
        return horizonte;
    }

    public int[] getContemplacoesPorSorteio() {
        return contemplacoesPorSorteio.clone();
    }

    public int[] getContemplacoesPorLance() {
        return contemplacoesPorLance.clone();
    }

    public int[] getRestituicoes() {
        return restituicoes.clone();
    }

    public int[] getAtivas() {
        return ativas.clone();
    }

    public double[] getSaldo() {
        return saldo.clone();
    }

    public boolean[] getSorteioNaoRealizado() {
        return sorteioNaoRealizado.clone();
    }

    public double getLancesLivres() {
        return lancesLivres;
    }

    public double getLancesEmbutidos() {
        return lancesEmbutidos;
    }

    /** O grupo ao fim da simulação, só para leitura. */
    public Grupo getGrupo() {
        return grupo;
    }
}
