package br.com.devstore.interfaces;

/**
 * Contrato para itens que aceitam cupom de desconto. Na DevStore, só o
 * Vestuario o implementa; o menu usa "instanceof Promocional" para saber,
 * em tempo de execução, se o cupom pode ser aplicado.
 */
public interface Promocional {

    /* Campos de interface são implicitamente public static final. */
    double DESCONTO_MAXIMO = 70.0;

    /**
     * Soma um cupom percentual (10 = 10%) ao desconto do item.
     *
     * @throws IllegalArgumentException se o percentual não for válido
     */
    void aplicarCupomDesconto(double percentual);
}
