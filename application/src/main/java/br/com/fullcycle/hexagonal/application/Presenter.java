package br.com.fullcycle.hexagonal.application;

public interface Presenter<UC_OUTPUT, RESPONSE> {
    RESPONSE present(UC_OUTPUT output);
    RESPONSE present(Throwable error);
}
