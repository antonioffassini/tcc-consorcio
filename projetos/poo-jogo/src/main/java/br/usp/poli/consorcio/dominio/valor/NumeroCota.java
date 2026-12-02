package br.usp.poli.consorcio.dominio.valor;

/**
 * Objeto de valor: o número de uma cota dentro do grupo. É a identidade da entidade
 * {@code Cota}: duas cotas com o mesmo perfil e o mesmo saldo continuam diferentes se os
 * números forem diferentes.
 */
public final class NumeroCota {

    private final int numero;

    public NumeroCota(int numero) {
        if (numero <= 0) {
            throw new IllegalArgumentException("Número de cota começa em 1: " + numero);
        }
        this.numero = numero;
    }

    public int comoInteiro() {
        return numero;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof NumeroCota)) return false;
        return numero == ((NumeroCota) o).numero;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(numero);
    }

    @Override
    public String toString() {
        return "cota " + numero;
    }
}
