import java.util.Comparator;

public class BuscaSequencial<T> implements IBuscador<T> {
    private long comparacoes;
    private long inicio;
    private long fim;
    private T[] dados;
    private Comparator<T> comparador;

    public BuscaSequencial(T[] dados){
        this.dados = dados;
    }

    @Override
    public long getComparacoes() {
        return comparacoes;
    }

    @Override
    public double getTempo() {
        if(inicio == 0 || fim == 0)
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

        for (int i = 0; i < dados.length; i++) {
            comparacoes++;
            if (dado == null ? dados[i] == null : dado.equals(dados[i])) {
                fim = System.nanoTime();
                return dados[i];
            }
        }

        fim = System.nanoTime();
        return null;
    }
}
