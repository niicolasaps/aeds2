import java.util.Arrays;

public class MergeSort<T extends Comparable<T>> implements IOrdenador<T> {
    private long comparacoes;
    private long movimentacoes;
    private long tempoOrdenacao;

    public MergeSort() {
        this.comparacoes = 0;
        this.movimentacoes = 0;
    }

    @Override
    public T[] ordenar(T[] dados) {
        long inicio = System.nanoTime();
        T[] dadosOrdenados = Arrays.copyOf(dados, dados.length);
        mergeSort(dadosOrdenados, 0, dadosOrdenados.length - 1);
        tempoOrdenacao = System.nanoTime() - inicio;
        return dadosOrdenados;
    }

    private void mergeSort(T[] array, int esquerda, int direita) {
        if (esquerda < direita) {
            int meio = (esquerda + direita) / 2;
            mergeSort(array, esquerda, meio);
            mergeSort(array, meio + 1, direita);
            merge(array, esquerda, meio, direita);
        }
    }

    private void merge(T[] array, int esquerda, int meio, int direita) {
        int n1 = meio - esquerda + 1;
        int n2 = direita - meio;

        T[] esquerdaArray = Arrays.copyOfRange(array, esquerda, meio + 1);
        T[] direitaArray = Arrays.copyOfRange(array, meio + 1, direita + 1);

        int i = 0, j = 0, k = esquerda;
        while (i < n1 && j < n2) {
            comparacoes++;
            if (esquerdaArray[i].compareTo(direitaArray[j]) <= 0) {
                array[k++] = esquerdaArray[i++];
            } else {
                array[k++] = direitaArray[j++];
            }
            movimentacoes++;
        }

        while (i < n1) {
            array[k++] = esquerdaArray[i++];
            movimentacoes++;
        }

        while (j < n2) {
            array[k++] = direitaArray[j++];
            movimentacoes++;
        }
    }

    @Override
    public long getComparacoes() {
        return comparacoes;
    }

    @Override
    public long getMovimentacoes() {
        return movimentacoes;
    }

    @Override
    public double getTempoOrdenacao() {
        return tempoOrdenacao / 1_000_000.0; 
    }
}