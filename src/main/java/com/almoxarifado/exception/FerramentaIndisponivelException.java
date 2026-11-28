package com.almoxarifado.exception;

/**
 * Lançada quando o gestor tenta registrar a retirada de uma ferramenta
 * que não tem nenhuma unidade disponível.
 */
public class FerramentaIndisponivelException extends RegraNegocioException {

    private static final long serialVersionUID = 1L;

    public FerramentaIndisponivelException(String nomeFerramenta) {
        super("A ferramenta \"" + nomeFerramenta + "\" não tem unidades disponíveis no momento.");
    }
}
