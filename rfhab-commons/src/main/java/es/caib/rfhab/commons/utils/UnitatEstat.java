package es.caib.rfhab.commons.utils;

public enum UnitatEstat {

	VIGENT("V"),
	NO_VIGENT("F"),
	PENDENT_REVISION("R");

	private final String value;

	UnitatEstat(String value) {
		this.value = value;
	}

	public String getValue() {
		return value;
	}
}
