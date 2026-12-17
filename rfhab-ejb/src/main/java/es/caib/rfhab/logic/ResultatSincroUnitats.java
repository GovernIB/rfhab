package es.caib.rfhab.logic;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class ResultatSincroUnitats {

    private final boolean calRevisio;
    private final String observacions;
    private final List<LlocSincroRevisio> llocsPerRevisar;

    public ResultatSincroUnitats(boolean calRevisio, String observacions,
            List<LlocSincroRevisio> llocsPerRevisar) {
        this.calRevisio = calRevisio;
        this.observacions = observacions;
        this.llocsPerRevisar = Collections.unmodifiableList(new ArrayList<LlocSincroRevisio>(llocsPerRevisar));
    }

    public boolean isCalRevisio() {
        return calRevisio;
    }

    public String getObservacions() {
        return observacions;
    }

    public List<LlocSincroRevisio> getLlocsPerRevisar() {
        return llocsPerRevisar;
    }
}
