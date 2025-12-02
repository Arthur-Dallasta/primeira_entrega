package br.csi.avaliadordeprojetos.exception;

public class InvalidStockOperationException extends RuntimeException {
    public InvalidStockOperationException(String message){
        super(message);
    }
}
