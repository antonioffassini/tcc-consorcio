package br.usp.poli.consorcio.dominio.grupo;

import br.usp.poli.consorcio.dominio.valor.Valor;

/** Cota ativa e adimplente que ainda não recebeu o crédito ({@code ATIVA} no motor Python). */
public class NaoContemplada extends SituacaoCota {

    @Override
    public String nome() {
        return "NaoContemplada";
    }

    @Override
    public boolean pagaParcela() {
        return true;
    }

    @Override
    public boolean concorreComoAtiva() {
        return true;
    }

    @Override
    public boolean podeDarLance() {
        return true;
    }

    @Override
    public boolean podeFicarInadimplente() {
        return true;
    }

    @Override
    public boolean ocupaVaga() {
        return true;
    }

    @Override
    public boolean podeSerExcluida() {
        return true;
    }

    @Override
    public Valor custoDeContemplacao(Cota cota) {
        return Valor.CREDITO;
    }
}
