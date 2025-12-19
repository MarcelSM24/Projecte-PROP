package gestio.enquestes.domini.models.clustering;

import gestio.enquestes.domini.models.RespostaAPregunta;
import gestio.enquestes.domini.models.clustering.distancies.DistanciaHeterogenia;

import java.util.List;
import java.util.ArrayList;

/**
 * Representa un medoid (element central) d'un clúster.
 * 
 * Un medoid és sempre un individu real existent en el conjunt de dades.
 * És l'individu del clúster que minimitza la suma de distàncies respecte a la
 * resta de membres.
 * S'utilitza principalment en l'algoritme K-Medoids.
 * 
 * @author Marcel Sanz Magnusson
 */
public class Medoid implements IClusterRepresentant {

    /** Índex de l'individu real que actua com a medoid. */
    private int indexIndividu;

    /**
     * Còpia opcional dels valors de l'individu per optimització.
     * Pot ser null si només es treballa amb l'índex.
     */
    private List<RespostaAPregunta> valors;

    /**
     * Constructor que crea un medoid només amb l'índex de l'individu.
     * 
     * @param indexIndividu Índex de l'individu real.
     */
    public Medoid(int indexIndividu) {
        this(indexIndividu, null);
    }

    /**
     * Constructor que crea un medoid amb l'índex i una còpia dels seus valors.
     * 
     * @param indexIndividu Índex de l'individu real.
     * @param valors        Llista de respostes de l'individu (opcional).
     * @throws IllegalArgumentException si l'índex és negatiu.
     */
    public Medoid(int indexIndividu, List<RespostaAPregunta> valors) {
        if (indexIndividu < 0) {
            throw new IllegalArgumentException("L'índex de l'individu no pot ser negatiu");
        }
        this.indexIndividu = indexIndividu;
        this.valors = valors != null ? new ArrayList<>(valors) : null;
    }

    /**
     * Obté la dimensió del medoid, si els valors estan disponibles.
     * 
     * @return Nombre de components, o 0 si no hi ha valors en memòria cau.
     */
    public int getDimensio() {
        return valors != null ? valors.size() : 0;
    }

    /**
     * Comprova la igualtat entre dos medoids.
     * Dos medoids són iguals si refereixen al mateix individu.
     * 
     * @param obj Objecte a comparar.
     * @return True si són iguals, False altrament.
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;
        if (obj == null || getClass() != obj.getClass())
            return false;
        Medoid other = (Medoid) obj;
        return indexIndividu == other.indexIndividu;
    }

    /**
     * Obté l'índex de l'individu que actua com a medoid.
     * 
     * @return Índex de l'individu.
     */
    @Override
    public Integer getIndexIndividu() {
        return indexIndividu;
    }

    /**
     * Calcula el codi de hash basant-se en l'índex de l'individu.
     * 
     * @return Codi de hash.
     */
    @Override
    public int hashCode() {
        return 31 * indexIndividu;
    }

    /**
     * Obté els valors de l'individu medoid (si estan disponibles en memòria).
     * 
     * @return Llista de respostes o null.
     */
    @Override
    public List<RespostaAPregunta> getValors() {
        return valors != null ? new ArrayList<>(valors) : null;
    }

    @Override
    public double calcularDistancia(int indexIndividu, DistanciaHeterogenia funcioDistancia) {
        return funcioDistancia.calcularDistanciaEntreIndividus(indexIndividu, this.indexIndividu);
    }
}
