package gestio.enquestes.domini.models.clustering;

import gestio.enquestes.domini.models.RespostaAPregunta;
import gestio.enquestes.domini.models.clustering.distancies.DistanciaHeterogenia;

import java.util.List;
import java.util.ArrayList;

/**
 * Representa un medoid (individu real representatiu) d'un cluster.
 * 
 * A diferència d'un centroide, un medoid és sempre un individu real de les
 * dades,
 * identificat per l'índex de la seva resposta a l'enquesta. El vector
 * representatiu
 * és una còpia de les coordenades d'aquest individu.
 * 
 * @author Marcel Sanz Magnusson
 */
public class Medoid implements IClusterRepresentant {

    private int indexIndividu;
    /** Índex de l'individu real que és el medoid */
    private List<RespostaAPregunta> valors;

    /** Valors heterogenis del medoid */

    /**
     * Constructor que crea un medoid amb l'índex de l'individu.
     * 
     * @param indexIndividu Índex de l'individu real que representa el medoid
     */
    public Medoid(int indexIndividu) {
        this(indexIndividu, null);
    }

    /**
     * Constructor que crea un medoid amb l'índex i valors.
     * 
     * @param indexIndividu Índex de l'individu real
     * @param valors        Llista de respostes (opcional, pot ser null si no es fan
     *                      servir)
     */
    public Medoid(int indexIndividu, List<RespostaAPregunta> valors) {
        if (indexIndividu < 0) {
            throw new IllegalArgumentException("L'índex de l'individu no pot ser negatiu");
        }
        this.indexIndividu = indexIndividu;
        this.valors = valors != null ? new ArrayList<>(valors) : null;
    }

    /**
     * Retorna la dimensió del medoid (nombre de components).
     * 
     * @return Nombre de coordenades
     */
    public int getDimensio() {
        return valors != null ? valors.size() : 0;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;
        if (obj == null || getClass() != obj.getClass())
            return false;
        Medoid other = (Medoid) obj;
        return indexIndividu == other.indexIndividu;
    }

    @Override
    public Integer getIndexIndividu() {
        return indexIndividu;
    }

    @Override
    public int hashCode() {
        return 31 * indexIndividu;
    }

    @Override
    public List<RespostaAPregunta> getValors() {
        return valors != null ? new ArrayList<>(valors) : null;
    }

    @Override
    public double calcularDistancia(int indexIndividu, DistanciaHeterogenia funcioDistancia) {
        return funcioDistancia.calcularDistanciaEntreIndividus(indexIndividu, this.indexIndividu);
    }
}
