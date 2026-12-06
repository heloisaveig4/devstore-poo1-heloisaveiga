package br.com.devstore.exception;

/**
 * Sinaliza problema com o código de um produto: código que não existe,
 * código zero ou negativo no cadastro, ou código já cadastrado.
 *
 * Herda de Exception (e não de RuntimeException), então é uma exceção
 * checada: quem chama o método precisa tratá-la com try-catch ou
 * declará-la com throws.
 */
public class CodigoInvalidoException extends Exception {

    private static final long serialVersionUID = 1L;

    private final int codigoInformado;

    public CodigoInvalidoException(int codigoInformado, String mensagem) {
        super(mensagem);
        this.codigoInformado = codigoInformado;
    }

    public int getCodigo() {
        return codigoInformado;
    }
}
