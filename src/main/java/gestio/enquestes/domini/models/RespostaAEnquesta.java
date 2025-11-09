package gestio.enquestes.domini.models;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class RespostaAEnquesta {

    private final Contestador contestador;
    private final Enquesta enquesta;
    private final List<RespostaAPregunta> respostes;
    private final LocalDateTime dataResposta;

    public RespostaAEnquesta(Contestador contestador, Enquesta enquesta, List<RespostaAPregunta> respostes) {
        if (contestador == null) throw new IllegalArgumentException("Contestador no pot ser null");
        if (enquesta == null) throw new IllegalArgumentException("Enquesta no pot ser null");
        if (respostes == null) throw new IllegalArgumentException("Llista de respostes no pot ser null");
        if (respostes.size() != enquesta.getPreguntes().size()) {
            throw new IllegalArgumentException(
                    "Nombre de respostes (" + respostes.size() + ") no coincideix amb nombre de preguntes (" + enquesta.getPreguntes().size() + ")"
            );
        }

        this.contestador = contestador;
        this.enquesta = enquesta;
        this.respostes = new ArrayList<>(respostes);
        this.dataResposta = LocalDateTime.now();
    }

    public Contestador getContestador() {
        return contestador;
    }

    public Enquesta getEnquesta() {
        return enquesta;
    }

    public List<RespostaAPregunta> getRespostes() {
        return Collections.unmodifiableList(respostes);
    }

    public LocalDateTime getDataResposta() {
        return dataResposta;
    }

    @Override
    public String toString() {
        return "RespostaAEnquesta{" +
                "contestador=" + contestador.getNomUsuari() +
                ", enquesta=" + enquesta.getCodiEnquesta() +
                ", respostes=" + respostes.size() +
                ", dataResposta=" + dataResposta +
                '}';
    }
}