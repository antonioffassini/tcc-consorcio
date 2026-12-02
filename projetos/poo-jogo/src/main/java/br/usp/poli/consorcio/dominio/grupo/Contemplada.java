package br.usp.poli.consorcio.dominio.grupo;

/**
 * Cota que já recebeu o crédito. Continua pagando até quitar o saldo devedor. No modelo do
 * TCC ela não é excluída (a exclusão de contemplado, Res. BCB 285, art. 33, está fora).
 */
public class Contemplada extends SituacaoCota {

    @Override
    public String nome() {
        return "Contemplada";
    }

    @Override
    public boolean pagaParcela() {
        return true;
    }

    @Override
    public boolean ocupaVaga() {
        return true;
    }
}
