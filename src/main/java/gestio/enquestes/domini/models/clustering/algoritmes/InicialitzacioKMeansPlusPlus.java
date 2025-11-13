package gestio.enquestes.domini.models.clustering.algoritmes;

import gestio.enquestes.domini.models.Enquesta;
import gestio.enquestes.domini.models.clustering.distancies.DistanciaHeterogenia;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Implementació d'inicialització K-means++ per a K-means.
 *
 * <p>Aquest mètode utilitza l'estratègia K-means++ per escollir els medoids inicials:
 * <ol>
 *   <li>Escull el primer medoid uniformement a l'atzar</li>
 *   <li>Per cada medoid restant, escull un individu amb probabilitat proporcional
 *       al quadrat de la distància mínima als medoids ja seleccionats</li>
 * </ol>
 * Això garanteix una millor distribució inicial dels medoids.</p>
 */
public class InicialitzacioKMeansPlusPlus implements IInicialitzacioKMeans {

    private final Random random;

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
    public List<Integer> inicialitzarMedoids(Enquesta enquesta, int k, DistanciaHeterogenia funcioDistancia) {
        List<Integer> medoids = new ArrayList<>();
        int numIndividus = enquesta.getNumRespostes();
        int dimensio = enquesta.getPreguntes().size();
        double[] placeholder = new double[dimensio];

        // Escollir el primer centroide a l'atzar
        int primerIndex = random.nextInt(numIndividus);
        medoids.add(primerIndex);

        // Escollir la resta de centroides
        for (int i = 1; i < k; i++) {
            double[] distanciesMinimes = new double[numIndividus];
            double sumaDistancies = 0.0;

            // Calcular la distància mínima de cada punt als centroides existents
            for (int j = 0; j < numIndividus; j++) {
                double distanciaMinima = Double.MAX_VALUE;

                for (Integer medoid : medoids) {
                    double dist = funcioDistancia.calcularDistancia(
                            placeholder,
                            placeholder,
                            j,
                            medoid
                    );
                    if (dist < distanciaMinima) {
                        distanciaMinima = dist;
                    }
                }

                distanciesMinimes[j] = distanciaMinima * distanciaMinima; // D²
                sumaDistancies += distanciesMinimes[j];
            }

            // Escollir el següent centroide proporcionalment a D²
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

            medoids.add(indexEscollit);
        }

        return medoids;
    }

    @Override
    public String getNom() {
        return "K-Means++";
    }

    /**
     * Obté el generador aleatori utilitzat.
     *
     * @return Generador aleatori
     */
    public Random getRandom() {
        return random;
    }
}

