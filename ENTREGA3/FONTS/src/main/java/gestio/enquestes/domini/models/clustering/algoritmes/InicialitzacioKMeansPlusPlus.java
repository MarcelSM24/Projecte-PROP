package gestio.enquestes.domini.models.clustering.algoritmes;

import gestio.enquestes.domini.models.Enquesta;
import gestio.enquestes.domini.models.clustering.distancies.DistanciaHeterogenia;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Estratègia d'inicialització K-Means++.
 * 
 * Millora la inicialització aleatòria escollint els centres inicials tal que
 * estiguin el més separats possible entre si.
 * 1. El primer centre s'escull aleatòriament.
 * 2. Els següents s'escullen amb una probabilitat proporcional al quadrat de la
 * distància al centre més proper ja escollit.
 * 
 * Això accelera la convergència i millora la qualitat final del clustering.
 * 
 * @author Marcel Sanz Magnusson
 */
public class InicialitzacioKMeansPlusPlus implements IInicialitzacio {

    /** Generador de nombres aleatoris. */
    private final Random random;

    /**
     * Constructor per defecte.
     */
    public InicialitzacioKMeansPlusPlus() {
        this(new Random());
    }

    /**
     * Constructor amb llavor específica.
     *
     * @param seed Llavor inicial.
     */
    public InicialitzacioKMeansPlusPlus(long seed) {
        this(new Random(seed));
    }

    /**
     * Constructor amb generador extern.
     *
     * @param random Objecte Random.
     */
    public InicialitzacioKMeansPlusPlus(Random random) {
        if (random == null) {
            throw new IllegalArgumentException("El generador aleatori no pot ser null");
        }
        this.random = random;
    }

    /**
     * Selecciona K índexs utilitzant l'algoritme K-Means++.
     *
     * @param enquesta        Enquesta amb les dades.
     * @param k               Nombre d'índexs a seleccionar.
     * @param funcioDistancia Funció de distància per calcular llibertat entre
     *                        punts.
     * @return Llista d'índexs seleccionats.
     */
    @Override
    public List<Integer> inicialitzarIndexInicials(Enquesta enquesta, int k, DistanciaHeterogenia funcioDistancia) {
        List<Integer> indicesSeleccionats = new ArrayList<>();
        int numIndividus = enquesta.getNumRespostes();

        // 1. Primer centre aleatori
        int primerIndex = random.nextInt(numIndividus);
        indicesSeleccionats.add(primerIndex);

        // 2. Resta de centres
        for (int i = 1; i < k; i++) {
            double[] distanciesMinimes = new double[numIndividus];
            double sumaDistancies = 0.0;

            for (int j = 0; j < numIndividus; j++) {
                double distanciaMinima = Double.MAX_VALUE;

                // Trobar distància al centre més proper dels ja escollits
                for (Integer indexSeleccionat : indicesSeleccionats) {
                    double dist = funcioDistancia.calcularDistanciaEntreIndividus(j, indexSeleccionat);
                    if (dist < distanciaMinima) {
                        distanciaMinima = dist;
                    }
                }

                distanciesMinimes[j] = distanciaMinima * distanciaMinima; // D(x)^2
                sumaDistancies += distanciesMinimes[j];
            }

            // Selecció estocàstica ponderada
            double valorAleatori = random.nextDouble() * sumaDistancies;
            double acumulat = 0.0;
            int indexEscollit = 0;

            for (int j = 0; j < numIndividus; j++) {
                acumulat += distanciesMinimes[j];
                if (acumulat >= valorAleatori) {
                    indexEscollit = j;
                    break;
                }
            }

            indicesSeleccionats.add(indexEscollit);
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
