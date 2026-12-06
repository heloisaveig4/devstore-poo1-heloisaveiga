package br.com.devstore.interfaces;

/**
 * Contrato para tudo o que a DevStore pode vender: saber informar o
 * preço de venda e emitir a nota fiscal do item.
 *
 * Por ser interface, o contrato não fica preso à hierarquia de Produto;
 * um futuro "Servico" (instalação, por exemplo) poderia implementá-lo também.
 */
public interface Vendavel {

    /** Preço de venda já com impostos, descontos e demais ajustes. */
    double calcularPrecoFinal();

    /** Texto da nota fiscal do item. */
    String gerarNotaFiscal();
}
