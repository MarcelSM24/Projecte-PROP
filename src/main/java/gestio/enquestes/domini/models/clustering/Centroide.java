package gestio.enquestes.domini.models.clustering;

import gestio.enquestes.domini.models.RespostaAPregunta;
import gestio.enquestes.domini.models.clustering.distancies.DistanciaHeterogenia;

import java.util.List;
import java.util.ArrayList;

/**
 * Representa el centroide (punt representatiu calculat) d'un cluster.
 * 
 * Un centroide és un punt que no correspon a cap individu real, sinó que
 * es calcula com a mitjana aritmètica dels vectors dels membres del cluster.
 * 
 * @author Marcel Sanz Magnusson
 */
public class Centroide implements IClusterRepresentant {

    private List<RespostaAPregunta> valors;

    /** Valors heterogenis del centroide */

    /**
     * Constructor que crea un centroide amb valors heterogenis.
     * 
     * @param valors Llista de respostes que formen el centroide
     */
    public Centroide(List<RespostaAPregunta> valors) {
        if (valors == null || valors.isEmpty()) {
            throw new IllegalArgumentException("Els valors no poden ser null o buits");
        }
        this.valors = new ArrayList<>(valors);
    }

    /**
     * Retorna la dimensió del centroide (nombre de components).
     * 
     * @return Nombre de coordenades
     */
    public int getDimensio() {
        return valors.size();
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;
        if (obj == null || getClass() != obj.getClass())
            return false;
        Centroide other = (Centroide) obj;
        return valors.equals(other.valors);
    }

    @Override
    public Integer getIndexIndividu() {
        // Un centroide no correspon a cap individu real
        return null;
    }

    @Override
    public int hashCode() {
        return valors.hashCode();
    }

    @Override
    public List<RespostaAPregunta> getValors() {
        return new ArrayList<>(valors);
    }

    @Override
    public double calcularDistancia(int indexIndividu, DistanciaHeterogenia funcioDistancia) {
        return funcioDistancia.calcularDistanciaACentroide(valors, indexIndividu);
    }
}
