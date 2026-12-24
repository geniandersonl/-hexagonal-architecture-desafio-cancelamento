package br.com.fullcycle.hexagonal.application;

public abstract class UseCase<INPUT, OUTPUT> {
    public abstract OUTPUT execute(INPUT input);

    public <T> T execute(final INPUT input, final Presenter<OUTPUT, T> presenter) {
        try {
            return presenter.present(execute(input));
        } catch (final Throwable t) {
            return presenter.present(t);
        }
    }
}
