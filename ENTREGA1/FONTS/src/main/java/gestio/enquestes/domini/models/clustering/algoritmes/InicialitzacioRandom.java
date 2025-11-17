package gestio.enquestes.domini.models.clustering.algoritmes;

import gestio.enquestes.domini.models.Enquesta;
import gestio.enquestes.domini.models.clustering.distancies.DistanciaHeterogenia;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Implementació d'inicialització aleatòria per a algorismes de clustering.
 *
 * Aquest mètode escull k índexs d'individus aleatòriament entre els disponibles.
 * Aquests índexs poden ser utilitzats per crear centroides (K-means) o medoids (K-medoids).
 * 
 * @author Marcel Sanz Magnusson
 */
public class InicialitzacioRandom implements IInicialitzacioKMeans {

    private final Random random; /** Generador aleatori */

    /**
     * Constructor amb un generador aleatori per defecte.
     */
    public InicialitzacioRandom() {
        this(new Random());
    }

    /**
     * Constructor amb una llavor per al generador aleatori.
     *
     * @param seed Llavor per al generador aleatori
     */
    public InicialitzacioRandom(long seed) {
        this(new Random(seed));
    }

    /**
     * Constructor amb un generador aleatori personalitzat.
     *
     * @param random Generador aleatori
     */
    public InicialitzacioRandom(Random random) {
        if (random == null) {
            throw new IllegalArgumentException("El generador aleatori no pot ser null");
        }
        this.random = random;
    }

    @Override
    public List<Integer> inicialitzarIndexInicials(Enquesta enquesta, int k, DistanciaHeterogenia funcioDistancia) {
        List<Integer> indicesSeleccionats = new ArrayList<>();
        List<Integer> indexsEscollits = new ArrayList<>();
        int numIndividus = enquesta.getNumRespostes();

        while (indicesSeleccionats.size() < k) {
            int index = random.nextInt(numIndividus);
            if (!indexsEscollits.contains(index)) {
                indicesSeleccionats.add(index);
                indexsEscollits.add(index);
            }
        }

        return indicesSeleccionats;
    }

    //Getter
    public Random getRandom() {
        return random;
    }
}

