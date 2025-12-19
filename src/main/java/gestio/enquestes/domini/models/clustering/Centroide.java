package gestio.enquestes.domini.models.clustering;

import gestio.enquestes.domini.models.RespostaAPregunta;
import gestio.enquestes.domini.models.clustering.distancies.DistanciaHeterogenia;

import java.util.List;
import java.util.ArrayList;

/**
 * Representa el centroide (punt central) d'un clúster.
 * 
 * Un centroide és un punt sintètic (no necessàriament un individu real)
 * calculat
 * com l'agregació (mitjana o moda) dels valors dels membres del clúster.
 * S'utilitza principalment en l'algoritme K-Means.
 * 
 * @author Marcel Sanz Magnusson
 */
public class Centroide implements IClusterRepresentant {

    /** Llista de valors (respostes) que defineixen la posició del centroide. */
    private List<RespostaAPregunta> valors;

    /**
     * Constructor que crea un centroide a partir d'uns valors donats.
     * 
     * @param valors Llista de respostes que formen el vector del centroide.
     * @throws IllegalArgumentException si la llista de valors és nul·la o buida.
     */
    public Centroide(List<RespostaAPregunta> valors) {
        if (valors == null || valors.isEmpty()) {
            throw new IllegalArgumentException("Els valors no poden ser null o buits");
        }
        this.valors = new ArrayList<>(valors);
    }

    /**
     * Obté la dimensió del centroide (nombre de variables o preguntes).
     * 
     * @return Nombre de components del vector.
     */
    public int getDimensio() {
        return valors.size();
    }

    /**
     * Comprova la igualtat entre dos centroides.
     * Dos centroides són iguals si tenen els mateixos valors en el mateix ordre.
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
        Centroide other = (Centroide) obj;
        return valors.equals(other.valors);
    }

    /**
     * Obté l'índex de l'individu (sempre null per a un Centroide).
     * 
     * @return null, ja que un Centroide és un punt sintètic.
     */
    @Override
    public Integer getIndexIndividu() {
        // Un centroide és un punt calculat, no correspon a un individu existent.
        return null;
    }

    /**
     * Calcula el codi de hash del centroide basant-se en els seus valors.
     * 
     * @return Codi de hash.
     */
    @Override
    public int hashCode() {
        return valors.hashCode();
    }

    /**
     * Obté els valors (respostes) que defineixen el centroide.
     * 
     * @return Llista de respostes.
     */
    @Override
    public List<RespostaAPregunta> getValors() {
        return new ArrayList<>(valors);
    }

    @Override
    public double calcularDistancia(int indexIndividu, DistanciaHeterogenia funcioDistancia) {
        return funcioDistancia.calcularDistanciaACentroide(valors, indexIndividu);
    }
}
