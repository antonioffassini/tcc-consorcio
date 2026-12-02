package br.usp.poli.consorcio.dominio.grupo;

/** Excluída que já recebeu a restituição. Estado final: não faz mais nada. */
public class Restituida extends SituacaoCota {

    @Override
    public String nome() {
        return "Restituida";
    }
}
