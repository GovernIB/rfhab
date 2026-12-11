package es.caib.rfhab.logic;

import java.util.List;

import javax.annotation.security.PermitAll;
import javax.ejb.Stateless;
import javax.ejb.TransactionAttribute;
import javax.ejb.TransactionAttributeType;
import javax.persistence.LockModeType;
import javax.persistence.TypedQuery;

import org.fundaciobit.genapp.common.KeyValue;
import org.fundaciobit.genapp.common.i18n.I18NException;
import org.fundaciobit.genapp.common.query.SelectMultipleKeyValue;
import org.hibernate.Hibernate;

import es.caib.rfhab.ejb.EntitatEJB;
import es.caib.rfhab.model.entity.Entitat;
import es.caib.rfhab.model.fields.EntitatFields;
import es.caib.rfhab.model.fields.EntitatQueryPath;
import es.caib.rfhab.model.fields.UnitatFields;
import es.caib.rfhab.persistence.EntitatJPA;

/**
 * 
 * @autor jagarcia
 * @autor jpou
 *
 */
@Stateless
public class EntitatLogicaEJB extends EntitatEJB implements EntitatLogicaService {

	@Override
	@PermitAll
	public long findEntitatByDir3(String dir3) {

		TypedQuery<EntitatJPA> query = getEntityManager().createQuery("SELECT e FROM EntitatJPA e WHERE e."
				+ EntitatFields.UNITATID.javaName + " IN ( SELECT u." + UnitatFields.UNITATID.javaName
				+ " FROM UnitatJPA u WHERE u." + UnitatFields.CODI.javaName + " = :dir3)",
				EntitatJPA.class);
		query.setParameter("dir3", dir3);

		List<EntitatJPA> entitats = query.getResultList();

		return (entitats.size() > 0) ? entitats.get(0).getEntitatID() : -1;
	}

	@Override
	@PermitAll
	public EntitatJPA findByPrimaryKey(Long _ID_) {
		return (EntitatJPA) super.findByPrimaryKey(_ID_);
	}

	@Override
	@PermitAll
	public EntitatJPA findByPrimaryKeyWithUnitat(Long _ID_) {
		EntitatJPA result = (EntitatJPA) super.findByPrimaryKey(_ID_);

		if (result != null) {
			Hibernate.initialize(result.getUnitat());
		}
		return result;
	}

	@Override
	@PermitAll
	public Entitat findByUnitatId(Long unitatId) throws I18NException {
		List<Entitat> entitatsTrobades = select(EntitatFields.UNITATID.equal(unitatId));
		if (entitatsTrobades == null || entitatsTrobades.size() == 0) {
			return null;
		}
		if (entitatsTrobades.size() > 1) {
			throw new I18NException("entitat.error.mesdunaunitat", unitatId.toString());
		}

		return entitatsTrobades.get(0);
	}

	@Override
	@PermitAll
	public String findCodiDir3ByEntitatId(Long entitatId) throws I18NException {
		// select *
		// from rfh_unitat ru
		// inner join rfh_entitat re on ru.unitatid = re.unitatid;
		SelectMultipleKeyValue<Long> smskv;
		final String SEPARATOR = "##";
		smskv = new SelectMultipleKeyValue<Long>(EntitatFields.ENTITATID.select, SEPARATOR,
				new EntitatQueryPath().UNITAT().CODI().select);
		List<KeyValue<Long>> list;
		list = executeQuery(smskv);
		for (KeyValue<Long> kv : list) {
			if (kv.getKey().equals(entitatId)) {
				return kv.getValue();
			}
		}
		return null;

		// EntitatQueryPath entitatQueryPath = new EntitatQueryPath();
		// Where unitatJoin =
		// entitatQueryPath.UNITAT().UNITATID().equal(UnitatFields.UNITATID);
		// Where entitatWhere = entitatQueryPath.ENTITATID().equal(entitatId);
		// java.util.List<Unitat> result = select(Where.AND(unitatJoin, entitatWhere));
		// return result.isEmpty() ? null : (UnitatJPA) result.get(0);
	}

	@Override
	@PermitAll
	public boolean isManteniment(Long entitatId) {
		if (entitatId == null) {
			return false;
		}

		EntitatJPA entitat = getEntityManager().find(EntitatJPA.class, entitatId);
		if (entitat == null) {
			return false;
		}
		getEntityManager().refresh(entitat);
		return entitat.isManteniment();
	}

	@Override
	@PermitAll
	@TransactionAttribute(TransactionAttributeType.REQUIRES_NEW)
	public boolean iniciarManteniment(Long entitatId) {
		if (entitatId == null) {
			throw new IllegalArgumentException("L'identificador de l'entitat és obligatori.");
		}

		EntitatJPA entitat = getEntityManager().find(EntitatJPA.class, entitatId, LockModeType.PESSIMISTIC_WRITE);
		if (entitat == null) {
			throw new IllegalArgumentException("No s'ha trobat l'entitat " + entitatId + ".");
		}
		if (entitat.isManteniment()) {
			return false;
		}

		entitat.setManteniment(true);
		return true;
	}

	@Override
	@PermitAll
	@TransactionAttribute(TransactionAttributeType.REQUIRES_NEW)
	public void finalitzarManteniment(Long entitatId) {
		if (entitatId == null) {
			throw new IllegalArgumentException("L'identificador de l'entitat és obligatori.");
		}

		EntitatJPA entitat = getEntityManager().find(EntitatJPA.class, entitatId, LockModeType.PESSIMISTIC_WRITE);
		if (entitat == null) {
			throw new IllegalArgumentException("No s'ha trobat l'entitat " + entitatId + ".");
		}

		entitat.setManteniment(false);
	}
}
