package gestio.enquestes.domini.models.clustering.algoritmes;

import gestio.enquestes.domini.models.Enquesta;
import gestio.enquestes.domini.models.clustering.distancies.DistanciaHeterogenia;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Estratègia d'inicialització aleatòria (Forgy method).
 * 
 * Selecciona K individus de l'enquesta de manera completament aleatòria i
 * uniforme
 * per actuar com a representants inicials (centroides o medoids).
 * És senzilla però pot portar a resultats subòptims si els punts inicials estan
 * molt junts.
 * 
 * @author Marcel Sanz Magnusson
 */
public class InicialitzacioRandom implements IInicialitzacio {

    /** Generador de nombres aleatoris. */
    private final Random random;

    /**
     * Constructor per defecte.
     */
    public InicialitzacioRandom() {
        this(new Random());
    }

    /**
     * Constructor amb llavor específica per a reproductibilitat.
     *
     * @param seed Llavor inicial.
     */
    public InicialitzacioRandom(long seed) {
        this(new Random(seed));
    }

    /**
     * Constructor amb objecte Random extern.
     *
     * @param random Objecte Random.
     */
    public InicialitzacioRandom(Random random) {
        if (random == null) {
            throw new IllegalArgumentException("El generador aleatori no pot ser null");
        }
        this.random = random;
    }

    /**
     * Selecciona K índexs aleatoris únics del conjunt de dades.
     *
     * @param enquesta        Enquesta amb les dades.
     * @param k               Nombre d'índexs a seleccionar.
     * @param funcioDistancia Funció de distància (no utilitzada en random, però
     *                        requerida per interfície).
     * @return Llista d'índexs seleccionats.
     */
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

    /**
     * Obté el generador de nombres aleatoris utilitzat.
     * 
     * @return Objecte Random.
     */
    public Random getRandom() {
        return random;
    }
}
