package gestio.enquestes.domini.models.clustering.algoritmes;

import gestio.enquestes.domini.models.Enquesta;
import gestio.enquestes.domini.models.clustering.Cluster;
import gestio.enquestes.domini.models.clustering.Clustering;
import gestio.enquestes.domini.models.clustering.IClusterRepresentant;
import gestio.enquestes.domini.models.clustering.distancies.DistanciaHeterogenia;

import java.util.List;

/**
 * Classe base abstracta per a algoritmes de clustering.
 * Proporciona funcionalitats comunes com la validació de paràmetres,
 * l'assignació
 * d'individus a clústers i la gestió inicial dels mateixos.
 * 
 * @author Marcel Sanz Magnusson
 */
public abstract class KMeansBase implements IAlgorismeClustering {

    /** Estratègia d'inicialització dels representants. */
    protected final IInicialitzacio inicialitzacio;

    /**
     * Constructor que defineix l'estratègia d'inicialització.
     *
     * @param inicialitzacio Estratègia d'inicialització (no pot ser null).
     */
    protected KMeansBase(IInicialitzacio inicialitzacio) {
        if (inicialitzacio == null) {
            throw new IllegalArgumentException("L'estratègia d'inicialització no pot ser null");
        }
        this.inicialitzacio = inicialitzacio;
    }

    /**
     * Valida els paràmetres bàsics abans d'executar el clustering.
     *
     * @param enquesta        Enquesta amb les dades.
     * @param k               Nombre de clústers.
     * @param funcioDistancia Funció de distància.
     * @throws IllegalArgumentException si algun paràmetre no és vàlid.
     */
    protected void validarParametres(Enquesta enquesta, int k, DistanciaHeterogenia funcioDistancia) {
        if (enquesta == null) {
            throw new IllegalArgumentException("Les dades no poden ser null");
        }
        int numIndividus = enquesta.getNumRespostes();
        if (numIndividus == 0) {
            throw new IllegalArgumentException("Les dades no poden estar buides");
        }
        if (k <= 0) {
            throw new IllegalArgumentException("k ha de ser positiu");
        }
        if (k > numIndividus) {
            throw new IllegalArgumentException(
                    "k (" + k + ") no pot ser superior al nombre d'individus (" + numIndividus + ")");
        }
        if (funcioDistancia == null) {
            throw new IllegalArgumentException("La funció de distància no pot ser null");
        }
    }

    /**
     * Determina quin és el clúster més proper per a un individu donat.
     * La distància es calcula respecte al representant (Centroide o Medoid) del
     * clúster.
     *
     * @param indexIndividu   Índex de l'individu a avaluar.
     * @param clusters        Llista de clústers disponibles.
     * @param clustering      Objecte Clustering contextual.
     * @param funcioDistancia Funció de distància a utilitzar.
     * @return L'índex del clúster més proper dins la llista.
     */
    protected int trobarClusterMesProper(int indexIndividu,
            List<Cluster> clusters,
            Clustering clustering,
            DistanciaHeterogenia funcioDistancia) {
        int clusterMesProper = 0;
        double distanciaMinima = Double.MAX_VALUE;

        for (int i = 0; i < clusters.size(); i++) {
            IClusterRepresentant representant = clusters.get(i).getRepresentant();
            double distancia = representant.calcularDistancia(indexIndividu, funcioDistancia);

            if (distancia < distanciaMinima) {
                distanciaMinima = distancia;
                clusterMesProper = i;
            }
        }

        return clusterMesProper;
    }

    /**
     * Assigna tots els individus de l'enquesta el seu clúster més proper.
     *
     * @param clusters        Llista de clústers.
     * @param clustering      Objecte Clustering contextual.
     * @param funcioDistancia Funció de distància.
     * @param numIndividus    Nombre total d'individus.
     */
    protected void assignarIndividusAClusters(List<Cluster> clusters,
            Clustering clustering,
            DistanciaHeterogenia funcioDistancia,
            int numIndividus) {
        for (int i = 0; i < numIndividus; i++) {
            int clusterMesProper = trobarClusterMesProper(i, clusters, clustering, funcioDistancia);
            clusters.get(clusterMesProper).afegirIndividu(i);
        }
    }

    /**
     * Buida el contingut (individus assignats) de tots els clústers.
     * S'utilitza a l'inici de cada iteració de l'algoritme.
     * 
     * @param clusters Llista de clústers a netejar.
     */
    protected void buidarClusters(List<Cluster> clusters) {
        for (Cluster cluster : clusters) {
            cluster.buidar();
        }
    }

    /**
     * Mètode abstracte per a la creació dels clústers inicials.
     * Cada implementació (KMeans, KMedoids) defineix com es creen els representants
     * inicials.
     *
     * @param indexsInicials Llista d'índexs seleccionats per l'estratègia
     *                       d'inicialització.
     * @param clustering     Objecte Clustering contextual.
     * @return Llista de clústers inicialitzats.
     */
    protected abstract List<Cluster> crearClustersInicials(List<Integer> indexsInicials, Clustering clustering);

    /**
     * Obté l'estratègia d'inicialització configurada.
     * 
     * @return Objecte d'inicialització.
     */
    public IInicialitzacio getInicialitzacio() {
        return inicialitzacio;
    }

}
