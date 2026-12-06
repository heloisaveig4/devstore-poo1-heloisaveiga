package br.com.devstore.exception;

/**
 * Sinaliza tentativa de vender mais unidades do que o estoque possui.
 * Também é uma exceção checada.
 */
public class EstoqueEsgotadoException extends Exception {

    private static final long serialVersionUID = 1L;

    private final int disponivel;
    private final int solicitada;

    public EstoqueEsgotadoException(String nomeProduto, int disponivel, int solicitada) {
        // A mensagem é montada aqui para ficar igual em qualquer lugar que a exceção seja tratada.
        super(String.format("Estoque insuficiente para '%s': pedido de %d unidade(s), mas só há %d.",
                nomeProduto, solicitada, disponivel));
        this.disponivel = disponivel;
        this.solicitada = solicitada;
    }

    public int getQuantidadeDisponivel() {
        return disponivel;
    }

    public int getQuantidadeSolicitada() {
        return solicitada;
    }
}
