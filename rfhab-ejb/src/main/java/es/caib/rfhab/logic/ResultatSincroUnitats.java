package es.caib.rfhab.logic;

public final class ResultatSincroUnitats {

    private final boolean calRevisio;
    private final String observacions;

    public ResultatSincroUnitats(boolean calRevisio, String observacions) {
        this.calRevisio = calRevisio;
        this.observacions = observacions;
    }

    public boolean isCalRevisio() {
        return calRevisio;
    }

    public String getObservacions() {
        return observacions;
    }
}
