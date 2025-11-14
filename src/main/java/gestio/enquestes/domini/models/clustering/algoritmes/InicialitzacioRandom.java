package gestio.enquestes.domini.models.clustering.algoritmes;

import gestio.enquestes.domini.models.Enquesta;
import gestio.enquestes.domini.models.clustering.distancies.DistanciaHeterogenia;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Implementació d'inicialització aleatòria per a K-means.
 *
 * Aquest mètode escull k medoids aleatòriament entre els individus disponibles.
 * 
 * @author Marcel Sanz Magnusson
 */
public class InicialitzacioRandom implements IInicialitzacioKMeans {

    private final Random random;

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
    public List<Integer> inicialitzarMedoids(Enquesta enquesta, int k, DistanciaHeterogenia funcioDistancia) {
        List<Integer> medoids = new ArrayList<>();
        List<Integer> indexsEscollits = new ArrayList<>();
        int numIndividus = enquesta.getNumRespostes();

        while (medoids.size() < k) {
            int index = random.nextInt(numIndividus);
            if (!indexsEscollits.contains(index)) {
                medoids.add(index);
                indexsEscollits.add(index);
            }
        }

        return medoids;
    }

    //Getter
    public Random getRandom() {
        return random;
    }
}

