import java.util.Comparator;

public class BuscaBinaria<T> implements IBuscador<T> {
    private long comparacoes;
    private long inicio;
    private long fim;
    private T[] dados;
    private Comparator<T> comparador;

    public BuscaBinaria(T[] dados, Comparator<T> comparador) {
        this.dados = dados;
        this.comparador = comparador;
    }

    @Override
    public long getComparacoes() {
        return comparacoes;
    }

    @Override
    public double getTempo() {
        if (inicio == 0)
            throw new IllegalStateException("Não foi feita nenhuma busca.");

        return fim - inicio;
    }

    @Override
    public T buscar(T dado) {
        if (dados == null || dados.length == 0) {
            return null;
        }
        comparacoes = 0;
        inicio = System.nanoTime();
        T resultado = buscarRecursivo(dado, 0, dados.length - 1);
        fim = System.nanoTime();
        return resultado;
    }

    private T buscarRecursivo(T dado, int inicioBusca, int fimBusca) {
        if (inicioBusca > fimBusca) {
            return null;
        }

        int meio = (inicioBusca + fimBusca) / 2;
        comparacoes++;
        int comparacao = comparador.compare(dado, dados[meio]);

        if (comparacao == 0) {
            return dados[meio];
        } else if (comparacao < 0) {
            return buscarRecursivo(dado, inicioBusca, meio - 1);
        } else {
            return buscarRecursivo(dado, meio + 1, fimBusca);
        }
    }

}
