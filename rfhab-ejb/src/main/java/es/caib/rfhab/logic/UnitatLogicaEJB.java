package es.caib.rfhab.logic;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.annotation.security.RolesAllowed;
import javax.annotation.security.PermitAll;
import javax.ejb.EJB;
import javax.ejb.Stateless;

import org.fundaciobit.genapp.common.i18n.I18NException;
import org.fundaciobit.genapp.common.query.Where;
import org.apache.commons.lang3.StringUtils;
import es.caib.dir3caib.ws.api.unidad.UnidadWs;
import es.caib.rfhab.commons.utils.Constants;
import es.caib.rfhab.commons.utils.UnitatEstat;
import es.caib.rfhab.ejb.SincroUnitatsService;
import es.caib.rfhab.ejb.UnitatEJB;
import es.caib.rfhab.model.dao.IUnitatManager;
import es.caib.rfhab.model.entity.Entitat;
import es.caib.rfhab.model.entity.HistoricLloc;
import es.caib.rfhab.model.entity.Lloc;
import es.caib.rfhab.model.entity.SincroUnitats;
import es.caib.rfhab.model.entity.Unitat;
import es.caib.rfhab.model.fields.EntitatFields;
import es.caib.rfhab.model.fields.LlocFields;
import es.caib.rfhab.model.fields.UnitatFields;
import es.caib.rfhab.persistence.HistoricLlocJPA;
import es.caib.rfhab.persistence.SincroUnitatsJPA;
import es.caib.rfhab.persistence.UnitatJPA;

/**
 * 
 * @autor jpou
 *
 */
@Stateless
public class UnitatLogicaEJB extends UnitatEJB implements UnitatLogicaService {

    @EJB(mappedName = EntitatLogicaService.JNDI_NAME)
    private EntitatLogicaService entitatLogicaEjb;

    @EJB(mappedName = LlocLogicaService.JNDI_NAME)
    private LlocLogicaService llocLogicaEjb;

    @EJB(mappedName = SincroUnitatsService.JNDI_NAME)
    private SincroUnitatsService sincroUnitatsEjb;

    @EJB(mappedName = HistoricLlocLogicaService.JNDI_NAME)
    private HistoricLlocLogicaService historicLlocLogicaEjb;

    @Override
    @PermitAll
    public UnitatJPA findByPrimaryKey(Long _ID_) {
        return (UnitatJPA) super.findByPrimaryKey(_ID_);
    }

    public static Unitat findByCodiDir3(IUnitatManager um, String codi, int versio) throws I18NException {
        Where codiDir3W = UnitatFields.CODI.equal(codi);
        Where versioW = UnitatFields.VERSIO.equal(versio);
        List<Unitat> resultats = um.select(Where.AND(codiDir3W, versioW));
        return getUnitatMaxVersio(resultats);
    }

    @Override
    @PermitAll
    public Unitat findByCodiDir3(String codi) throws I18NException {
        Where codiDir3W = UnitatFields.CODI.equal(codi);
        List<Unitat> resultats = this.select(codiDir3W);

        return getUnitatMaxVersio(resultats);
        // return UnitatLogicaEJB.findByCodiDir3(this, codi);
    }

    private static Unitat getUnitatMaxVersio(List<Unitat> resultats) {
        if (resultats == null || resultats.size() == 0) {
            return null;
        }
        Unitat unitatMaxVersio = resultats.get(0);
        for (Unitat unitat : resultats) {
            if (unitat.getVersio() > unitatMaxVersio.getVersio()) {
                unitatMaxVersio = unitat;
            }
        }
        return unitatMaxVersio;
    }

    @Override
    @PermitAll
    public Unitat findByCodiDir3(String codi, int versio) throws I18NException {
        Where codiDir3W = UnitatFields.CODI.equal(codi);
        Where versioW = UnitatFields.VERSIO.equal(versio);
        List<Unitat> resultats = this.select(Where.AND(codiDir3W, versioW));
        return getUnitatMaxVersio(resultats);
    }

    @Override
    @PermitAll
    public Unitat findUnitatMare(Long unitatId) throws I18NException {
        return findUnitatMare(unitatId, null);
    }

    @Override
    @PermitAll
    public Unitat findUnitatMare(String codiDir3unitat, Long unitatIdTope) throws I18NException {
        Unitat unitatTrobada = findByCodiDir3(codiDir3unitat);
        if (unitatTrobada == null) {
            log.warn("No s'ha trobat unitat amb codi Dir3 " + codiDir3unitat);
            return null;
        }
        return findUnitatMare(unitatTrobada.getUnitatID(), unitatIdTope);
    }

    @Override
    @PermitAll
    public Unitat findUnitatMare(String codiDir3unitat, Integer versioCodiDir3unitat, Long unitatIdTope)
            throws I18NException {
        Unitat unitatTrobada = findByCodiDir3(codiDir3unitat, versioCodiDir3unitat == null ? 1 : versioCodiDir3unitat);
        if (unitatTrobada == null) {
            log.warn("No s'ha trobat unitat amb codi Dir3 " + codiDir3unitat + " v" + versioCodiDir3unitat);
            return null;
        }
        return findUnitatMare(unitatTrobada.getUnitatID(), unitatIdTope);
    }

    @Override
    @PermitAll
    public Unitat findUnitatMare(Long unitatId, Long unitatIdTope) throws I18NException {
        // Cerca la unitat inicial amb el unitatId especificat
        Unitat unitatMare = findByPrimaryKey(unitatId);
        Unitat unitatActual = unitatMare;

        String unitatActualSuperior = unitatActual.getSuperior();

        // Itera fins que no hi hagi més "mares" (és a dir, fins que el camp "superior"
        // sigui null o no es trobi cap coincidència)
        while (unitatActual != null && unitatActualSuperior != null && !unitatActualSuperior.isEmpty()
                && unitatActual.getUnitatID() != unitatIdTope) {
            unitatActualSuperior = unitatActual.getSuperior();
            unitatActual = null;
            List<Unitat> unitatsTrobades = select(UnitatFields.CODI.equal(unitatActualSuperior));
            if (unitatsTrobades != null && unitatsTrobades.size() > 0) {
                unitatActual = unitatsTrobades.get(0);
                unitatMare = unitatActual; // Actualitza la unitat mare si es troba una nova unitat
            }
        }

        // Retorna l'última unitat trobada (la "mare")
        return unitatMare;
    }

    @Override
    @PermitAll
    public List<Unitat> findAllReferencingUnitats(List<Unitat> unitats, String codiInicial) {
        List<Unitat> result = new ArrayList<>();
        List<String> codisPendents = new ArrayList<>();
        codisPendents.add(codiInicial);
        boolean entitatArrelAfegida = false;

        while (!codisPendents.isEmpty()) {
            String codiActual = codisPendents.remove(0);

            for (Unitat unitat : unitats) {
                // aquí només hauria d'entrar un pic per afegir la unitat "arrel". LLevar si no
                // es vol aquesta unitat. Però revisar el jsp perquè no està preparat per això,
                // ja que cerca l'entitat "arrel" dins el llistat d'unitats.
                if (!entitatArrelAfegida && codiInicial.equals(unitat.getCodi())) {
                    result.add(0, unitat);
                    entitatArrelAfegida = true;
                }
                if (codiActual.equals(unitat.getSuperior())) {
                    result.add(unitat);
                    codisPendents.add(unitat.getCodi());
                }
            }
        }

        return result;
    }

    @Override
    @RolesAllowed(Constants.ROLE_EJB_FULL_ACCESS)
    public ResultatSincroUnitats sincronitzarArbreDir3(List<UnidadWs> unitatsWs, String codiArrel,
            java.sql.Timestamp dataPrimeraSincro,
            Long usuariId, boolean primeraSincro) throws I18NException {
        log.info("Iniciant sincronització DIR3 per " + codiArrel + "; unitats rebudes="
                + (unitatsWs == null ? "null" : unitatsWs.size())
                + "; primera sincronització=" + primeraSincro
                + "; data primera sincronització=" + dataPrimeraSincro);
        if (unitatsWs == null) {
            throw new I18NException("error.sincronitzardir3caib");
        }
        if (StringUtils.isBlank(codiArrel) || usuariId == null) {
            throw new I18NException("error.sincronitzardir3caib");
        }
        Set<String> clausRebudes = new HashSet<String>();
        for (UnidadWs ws : unitatsWs) {
            if (ws == null || StringUtils.isBlank(ws.getCodigo()) || StringUtils.isBlank(ws.getDenominacion())) {
                throw new I18NException("error.sincronitzardir3caib");
            }
            if (!clausRebudes.add(clau(ws.getCodigo(), versioWs(ws)))) {
                throw new I18NException("error.sincronitzardir3caib");
            }
        }
        int unitatsDir3Vigents = 0;
        int unitatsDir3NoVigents = 0;
        for (UnidadWs ws : unitatsWs) {
            if (UnitatEstat.VIGENT.getValue().equals(ws.getCodigoEstadoEntidad())) {
                unitatsDir3Vigents++;
            } else {
                unitatsDir3NoVigents++;
            }
        }
        log.info("Resposta DIR3 validada per " + codiArrel + ": rebudes=" + unitatsWs.size()
                + ", vigents=" + unitatsDir3Vigents + ", no vigents=" + unitatsDir3NoVigents);

        List<Unitat> existents = select(UnitatFields.UNITATID.isNotNull());
        log.info("Començant comparació DIR3 per " + codiArrel + ": unitats ja existents="
                + existents.size());
        Map<String, Unitat> perCodiVersio = new HashMap<String, Unitat>();
        for (Unitat existent : existents) {
            perCodiVersio.put(clau(existent.getCodi(), existent.getVersio()), existent);
        }

        Map<String, Unitat> sincronitzades = new LinkedHashMap<String, Unitat>();
        Map<String, List<UnidadWs>> substitucionsPerHistoric = new HashMap<String, List<UnidadWs>>();
        List<String> creades = new ArrayList<String>();
        List<String> actualitzades = new ArrayList<String>();
        List<String> donadesDeBaixa = new ArrayList<String>();
        List<String> avisos = new ArrayList<String>();
        List<String> detallsReferencies = new ArrayList<String>();
        List<LlocSincroRevisio> llocsPerRevisar = new ArrayList<LlocSincroRevisio>();
        Set<Long> baixesAquestaSincro = new HashSet<Long>();
        Set<String> vigentsRebudes = new HashSet<String>();

        for (UnidadWs ws : unitatsWs) {
            int versio = versioWs(ws);
            String clau = clau(ws.getCodigo(), versio);
            Unitat unitat = perCodiVersio.get(clau);
            boolean nova = unitat == null;
            if (nova) {
                UnitatJPA novaUnitat = new UnitatJPA();
                actualitzarDadesDir3(novaUnitat, ws);
                log.info("Creant unitat DIR3 " + ws.getCodigo() + " versió " + versio);
                try {
                    unitat = create(novaUnitat);
                } catch (I18NException e) {
                    log.error("Error creant unitat DIR3 " + ws.getCodigo() + " versió " + versio, e);
                    throw e;
                }
                creades.add(clau);
            } else {
                actualitzades.add(clau);
                if (UnitatEstat.VIGENT.getValue().equals(unitat.getEstat())
                        && !UnitatEstat.VIGENT.getValue().equals(ws.getCodigoEstadoEntidad())) {
                    baixesAquestaSincro.add(Long.valueOf(unitat.getUnitatID()));
                    donadesDeBaixa.add(clau);
                }
            }

            if (!nova) {
                actualitzarDadesDir3(unitat, ws);
            }
            sincronitzades.put(clau, unitat);
            perCodiVersio.put(clau, unitat);

            if (UnitatEstat.VIGENT.getValue().equals(ws.getCodigoEstadoEntidad())) {
                vigentsRebudes.add(clau);
                List<String> historics = ws.getHistoricosUO();
                if (historics != null) {
                    for (String historic : historics) {
                        if (StringUtils.isNotBlank(historic)) {
                            List<UnidadWs> substitucions = substitucionsPerHistoric.get(historic);
                            if (substitucions == null) {
                                substitucions = new ArrayList<UnidadWs>();
                                substitucionsPerHistoric.put(historic, substitucions);
                            }
                            substitucions.add(ws);
                        }
                    }
                }
            }
        }

        for (UnidadWs ws : unitatsWs) {
            if (ws == null || !UnitatEstat.VIGENT.getValue().equals(ws.getCodigoEstadoEntidad())) {
                continue;
            }
            int versio = versioWs(ws);
            for (Unitat existent : existents) {
                if (ws.getCodigo().equals(existent.getCodi()) && existent.getVersio() < versio
                        && UnitatEstat.VIGENT.getValue().equals(existent.getEstat())) {
                    existent.setEstat(UnitatEstat.NO_VIGENT.getValue());
                    donadesDeBaixa.add(clau(existent.getCodi(), existent.getVersio()));
                    baixesAquestaSincro.add(Long.valueOf(existent.getUnitatID()));
                }
            }
        }

        for (Unitat existent : existents) {
            if (substitucionsPerHistoric.containsKey(existent.getCodi())
                    && !vigentsRebudes.contains(clau(existent.getCodi(), existent.getVersio()))
                    && UnitatEstat.VIGENT.getValue().equals(existent.getEstat())) {
                existent.setEstat(UnitatEstat.NO_VIGENT.getValue());
                donadesDeBaixa.add(clau(existent.getCodi(), existent.getVersio()));
                baixesAquestaSincro.add(Long.valueOf(existent.getUnitatID()));
            }
        }

        Map<String, Unitat> perCodiVigent = new HashMap<String, Unitat>();
        for (Unitat unitat : existents) {
            afegirSiVigentMesRecent(perCodiVigent, unitat);
        }
        for (Unitat unitat : sincronitzades.values()) {
            afegirSiVigentMesRecent(perCodiVigent, unitat);
        }
        for (UnidadWs ws : unitatsWs) {
            if (ws == null) {
                continue;
            }
            Unitat unitat = sincronitzades.get(clau(ws.getCodigo(), versioWs(ws)));
            unitat.setArrel(ws.getCodUnidadRaiz());
            unitat.setArrelVersio(resoldreVersio(ws.getCodUnidadRaiz(), perCodiVigent));
            unitat.setSuperior(ws.getCodUnidadSuperior());
            unitat.setSuperiorVersio(resoldreVersio(ws.getCodUnidadSuperior(), perCodiVigent));
        }

        int referenciesActualitzades = 0;
        for (Unitat existent : existents) {
            if (!baixesAquestaSincro.contains(Long.valueOf(existent.getUnitatID()))) {
                continue;
            }
            Unitat novaUnitat = null;
            List<UnidadWs> candidates = substitucionsPerHistoric.get(existent.getCodi());
            if (candidates == null || candidates.isEmpty()) {
                Unitat mateixaUnitatActual = perCodiVigent.get(existent.getCodi());
                if (mateixaUnitatActual != null && mateixaUnitatActual.getUnitatID() != existent.getUnitatID()) {
                    novaUnitat = mateixaUnitatActual;
                }
            } else {
                novaUnitat = sincronitzades.get(clau(candidates.get(0).getCodigo(), versioWs(candidates.get(0))));
            }

            if (novaUnitat == null || novaUnitat.getUnitatID() == existent.getUnitatID()) {
                long referenciesPendents = comptarReferencies(existent.getUnitatID());
                if (referenciesPendents > 0) {
                    avisos.add("La unitat " + existent.getCodi() + " v" + existent.getVersio()
                            + " té " + referenciesPendents
                            + " referències i no té substituta DIR3 identificable; s'han conservat.");
                }
                continue;
            }

            log.info("Reassignant referències DIR3 de " + existent.getCodi() + " versió "
                    + existent.getVersio() + " a " + novaUnitat.getCodi() + " versió "
                    + novaUnitat.getVersio());
            boolean unitatDividida = candidates != null && candidates.size() > 1;
            int referenciesUnitat = reassignarReferencies(existent, novaUnitat, usuariId, unitatDividida,
                    llocsPerRevisar);
            referenciesActualitzades += referenciesUnitat;
            if (referenciesUnitat > 0) {
                detallsReferencies.add(existent.getCodi() + " v" + existent.getVersio() + " -> "
                        + novaUnitat.getCodi() + " v" + novaUnitat.getVersio() + " (" + referenciesUnitat + ")");
                if (unitatDividida) {
                    avisos.add("La unitat " + existent.getCodi() + " es divideix; assignada a "
                            + novaUnitat.getCodi() + " (primera substituta). Revisar referències.");
                }
            }
        }

        List<String> unitatsLlegatConservades = new ArrayList<String>();
        if (primeraSincro) {
            for (Unitat existent : existents) {
                if (UnitatEstat.VIGENT.getValue().equals(existent.getEstat())
                        && !vigentsRebudes.contains(clau(existent.getCodi(), existent.getVersio()))) {
                    existent.setEstat(UnitatEstat.PENDENT_REVISION.getValue());
                    unitatsLlegatConservades.add(clau(existent.getCodi(), existent.getVersio()));
                }
            }
            if (!unitatsLlegatConservades.isEmpty()) {
                avisos.add(unitatsLlegatConservades.size()
                        + " unitats manuals vigents no trobades a DIR3 s'han conservat per a revisió.");
            }
            log.info("Primera sincronització DIR3: " + unitatsLlegatConservades.size()
                    + " unitats manuals sense correspondència marcades amb estat "
                    + UnitatEstat.PENDENT_REVISION.getValue() + ": " + unitatsLlegatConservades);
        }

        String observacions = construirObservacions(creades, actualitzades, donadesDeBaixa,
                referenciesActualitzades, detallsReferencies, avisos, unitatsLlegatConservades);
        log.info("Canvis DIR3 preparats per " + codiArrel + ": creades=" + creades.size()
                + ", actualitzades=" + actualitzades.size() + ", no vigents=" + donadesDeBaixa.size()
                + ", manuals pendents de revisió=" + unitatsLlegatConservades.size()
                + ", referències reassignades=" + referenciesActualitzades
                + ", avisos=" + avisos.size());
        java.sql.Timestamp ara = new java.sql.Timestamp(System.currentTimeMillis());
        SincroUnitats registre = new SincroUnitatsJPA(ara, ara,
                dataPrimeraSincro == null ? ara : dataPrimeraSincro, codiArrel, observacions, usuariId);
        sincroUnitatsEjb.create(registre);
        log.info("Sincronització DIR3 completada per " + codiArrel + "; creades=" + creades.size()
                + "; actualitzades=" + actualitzades.size() + "; baixes=" + donadesDeBaixa.size()
                + "; referències reassignades=" + referenciesActualitzades + "; avisos=" + avisos.size());
        return new ResultatSincroUnitats(!avisos.isEmpty(), observacions, llocsPerRevisar);
    }

    private void actualitzarDadesDir3(Unitat unitat, UnidadWs ws) {
        unitat.setCodi(ws.getCodigo());
        unitat.setVersio(versioWs(ws));
        unitat.setDenominacio(ws.getDenominacion());
        unitat.setCooficial(ws.getDenomLenguaCooficial());
        unitat.setEstat(UnitatEstat.VIGENT.getValue().equals(ws.getCodigoEstadoEntidad())
                ? UnitatEstat.VIGENT.getValue()
                : UnitatEstat.NO_VIGENT.getValue());
    }

    private int versioWs(UnidadWs ws) {
        Long versio = ws.getVersion();
        if (versio == null) {
            return 0;
        }
        if (versio.longValue() > Integer.MAX_VALUE || versio.longValue() < Integer.MIN_VALUE) {
            throw new IllegalArgumentException("La versió DIR3 no es pot representar com a enter: " + versio);
        }
        return versio.intValue();
    }

    private String clau(String codi, int versio) {
        return codi + "#" + versio;
    }

    private void afegirSiVigentMesRecent(Map<String, Unitat> vigents, Unitat candidata) {
        if (!UnitatEstat.VIGENT.getValue().equals(candidata.getEstat())) {
            return;
        }
        Unitat actual = vigents.get(candidata.getCodi());
        if (actual == null || candidata.getVersio() > actual.getVersio()) {
            vigents.put(candidata.getCodi(), candidata);
        }
    }

    private Integer resoldreVersio(String codi, Map<String, Unitat> perCodiVigent) {
        if (StringUtils.isBlank(codi)) {
            return null;
        }
        Unitat unitat = perCodiVigent.get(codi);
        return unitat == null ? null : Integer.valueOf(unitat.getVersio());
    }

    private int reassignarReferencies(Unitat unitatAntiga, Unitat unitatNova, Long usuariId, boolean unitatDividida,
            List<LlocSincroRevisio> llocsPerRevisar) throws I18NException {
        int actualitzades = 0;
        List<Entitat> entitats = entitatLogicaEjb
                .select(EntitatFields.UNITATID.equal(unitatAntiga.getUnitatID()));
        for (Entitat entitat : entitats) {
            entitat.setUnitatID(Long.valueOf(unitatNova.getUnitatID()));
            entitatLogicaEjb.update(entitat);
            actualitzades++;
        }

        List<Lloc> llocs = llocLogicaEjb.select(Where.AND(
                LlocFields.UNITATID.equal(unitatAntiga.getUnitatID()), LlocFields.DATABAIXA.isNull()));
        for (Lloc lloc : llocs) {
            lloc.setUnitatID(unitatNova.getUnitatID());
            llocLogicaEjb.update(lloc);
            if (unitatDividida) {
                llocsPerRevisar.add(new LlocSincroRevisio(Long.valueOf(lloc.getLlocID()),
                        lloc.getCodiLlocPropi(), lloc.getNom(),
                        unitatAntiga.getCodi() + " v" + unitatAntiga.getVersio(),
                        unitatNova.getCodi() + " v" + unitatNova.getVersio()));
            }
            HistoricLlocJPA historicLloc = new HistoricLlocJPA();
            historicLloc.setLlocID(lloc.getLlocID());
            historicLloc.setNumeroCai(Constants.NUMEROCAI_BUIT);
            historicLloc.setDataCreacio(new java.sql.Timestamp(System.currentTimeMillis()));
            historicLloc.setUsuariID(usuariId);
            String observacions = "Unitat DIR3 del lloc " + lloc.getCodiLlocPropi()
                    + " canviada de " + unitatAntiga.getCodi() + " v" + unitatAntiga.getVersio()
                    + " a " + unitatNova.getCodi() + " v" + unitatNova.getVersio()
                    + " durant la sincronització DIR3.";
            HistoricLloc historicCreat = historicLlocLogicaEjb.create(historicLloc, observacions);
            log.info("Històric de Lloc creat: " + historicCreat.getHistoricllocID());
            actualitzades++;
        }
        return actualitzades;
    }

    private long comptarReferencies(long unitatId) throws I18NException {
        long entitats = entitatLogicaEjb.count(EntitatFields.UNITATID.equal(unitatId));
        long llocsActius = llocLogicaEjb.count(Where.AND(
                LlocFields.UNITATID.equal(unitatId), LlocFields.DATABAIXA.isNull()));
        return entitats + llocsActius;
    }

    private String construirObservacions(List<String> creades, List<String> actualitzades,
            List<String> donadesDeBaixa, int referenciesActualitzades, List<String> detallsReferencies,
            List<String> avisos, List<String> unitatsLlegatConservades) {
        List<String> notes = new ArrayList<String>();
        notes.add("Unitats creades (" + creades.size() + "): " + creades);
        notes.add("Unitats actualitzades (" + actualitzades.size() + "): " + actualitzades);
        notes.add("Unitats no vigents (" + donadesDeBaixa.size() + "): " + donadesDeBaixa);
        notes.add("Referències reassignades: " + referenciesActualitzades);
        if (!detallsReferencies.isEmpty()) {
            notes.add("Detall de reassignacions: " + detallsReferencies);
        }
        if (!unitatsLlegatConservades.isEmpty()) {
            notes.add("Unitats manuals conservades per a revisió: " + unitatsLlegatConservades);
        }
        if (!avisos.isEmpty()) {
            notes.add("Revisió manual necessària: " + avisos);
        }
        return String.join("\n", notes);
    }
}
