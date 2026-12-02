package es.caib.rfhab.logic;

import java.util.List;
import java.sql.Timestamp;

import javax.ejb.Local;
import org.fundaciobit.genapp.common.i18n.I18NException;

import es.caib.dir3caib.ws.api.unidad.UnidadWs;
import es.caib.rfhab.ejb.UnitatService;
import es.caib.rfhab.model.entity.Unitat;
import es.caib.rfhab.persistence.UnitatJPA;

/**
 * 
 * @author jpou
 *
 */
@Local
public interface UnitatLogicaService extends UnitatService {

    public static final String JNDI_NAME = "java:app/rfhab-ejb/UnitatLogicaEJB!es.caib.rfhab.logic.UnitatLogicaService";

    public UnitatJPA findByPrimaryKey(Long _ID_);

    public Unitat findByCodiDir3(String codi) throws I18NException;

    public Unitat findByCodiDir3(String codi, int versio) throws I18NException;

    public Unitat findUnitatMare(Long unitatId) throws I18NException;

    public Unitat findUnitatMare(String codiDir3unitat, Long unitatIdTope) throws I18NException;

    public Unitat findUnitatMare(String codiDir3unitat, Integer versioCodiDir3unitat, Long unitatIdTope)
            throws I18NException;

    public Unitat findUnitatMare(Long unitatId, Long unitatIdTope) throws I18NException;

    public List<Unitat> findAllReferencingUnitats(List<Unitat> unitats, String codiInicial);

    public ResultatSincroUnitats sincronitzarArbreDir3(List<UnidadWs> unitats, String codiArrel, Timestamp dataPrimeraSincro,
            Long usuariId, boolean primeraSincro) throws I18NException;

}
