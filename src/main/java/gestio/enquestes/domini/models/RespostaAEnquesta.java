package gestio.enquestes.domini.models;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class RespostaAEnquesta {

    private Contestador contestador;
    private List<RespostaAPregunta> respostes;
    private LocalDateTime dataResposta;

    public RespostaAEnquesta(Contestador contestador, Enquesta enquesta, List<RespostaAPregunta> respostes) {
        if (contestador == null) throw new IllegalArgumentException("Contestador no pot ser null");
        if (respostes == null) throw new IllegalArgumentException("Llista de respostes no pot ser null");
        if (respostes.size() != enquesta.getPreguntes().size()) {
            throw new IllegalArgumentException(
                    "Nombre de respostes (" + respostes.size() + ") no coincideix amb nombre de preguntes (" + enquesta.getPreguntes().size() + ")"
            );
        }

        this.contestador = contestador;
        this.respostes = new ArrayList<>(respostes);
        this.dataResposta = LocalDateTime.now();
    }


    public int getNumValors() {return respostes.size(); }

    public Contestador getContestador() {
        return contestador;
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
                "contestador=" + getContestador() +
                ", respostes=" + respostes.size() +
                ", dataResposta=" + dataResposta +
                '}';
    }
}