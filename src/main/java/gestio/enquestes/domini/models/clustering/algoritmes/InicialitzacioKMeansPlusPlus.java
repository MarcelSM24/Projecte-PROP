package gestio.enquestes.domini.models.clustering.algoritmes;

import gestio.enquestes.domini.models.Enquesta;
import gestio.enquestes.domini.models.clustering.distancies.DistanciaHeterogenia;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Implementació d'inicialització K-means++ per a algorismes de clustering.
 * 
 * Aquest mètode implementa l'algoritme K-means++ que selecciona els representants
 * inicials (centroides o medoids) de manera intel·ligent per millorar la qualitat
 * del clustering. Funciona tant per K-means com per K-medoids.
 * 
 * @author Marcel Sanz Magnusson
 */
public class InicialitzacioKMeansPlusPlus implements IInicialitzacioKMeans {

    private final Random random; /** Generador aleatori */

    /**
     * Constructor amb un generador aleatori per defecte.
     */
    public InicialitzacioKMeansPlusPlus() {
        this(new Random());
    }

    /**
     * Constructor amb una llavor per al generador aleatori.
     *
     * @param seed Llavor per al generador aleatori
     */
    public InicialitzacioKMeansPlusPlus(long seed) {
        this(new Random(seed));
    }

    /**
     * Constructor amb un generador aleatori personalitzat.
     *
     * @param random Generador aleatori
     */
    public InicialitzacioKMeansPlusPlus(Random random) {
        if (random == null) {
            throw new IllegalArgumentException("El generador aleatori no pot ser null");
        }
        this.random = random;
    }

    @Override
    public List<Integer> inicialitzarIndexInicials(Enquesta enquesta, int k, DistanciaHeterogenia funcioDistancia) {
        List<Integer> indicesSeleccionats = new ArrayList<>();
        int numIndividus = enquesta.getNumRespostes();

        // Escollir el primer centroide/medoid a l'atzar
        int primerIndex = random.nextInt(numIndividus);
        indicesSeleccionats.add(primerIndex);

        // Escollir la resta de representants inicials
        // Utilitzem distàncies entre individus perquè funciona tant per K-means com per K-medoids
        for (int i = 1; i < k; i++) {
            double[] distanciesMinimes = new double[numIndividus];
            double sumaDistancies = 0.0;

            // Calcular la distància mínima de cada punt als centroides/medoids existents
            for (int j = 0; j < numIndividus; j++) {
                double distanciaMinima = Double.MAX_VALUE;

                // Calcular distància a cada centroide/medoid (utilitzem distància entre individus)
                // Això funciona per a K-means (centroides inicials) i K-medoids (medoids)
                for (Integer indexSeleccionat : indicesSeleccionats) {
                    double dist = funcioDistancia.calcularDistanciaEntreIndividus(j, indexSeleccionat);
                    if (dist < distanciaMinima) {
                        distanciaMinima = dist;
                    }
                }

                distanciesMinimes[j] = distanciaMinima * distanciaMinima; // D²
                sumaDistancies += distanciesMinimes[j];
            }

            // Escollir el següent centroide/medoid proporcionalment a D²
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

    //Getter
    public Random getRandom() {
        return random;
    }
}

