package es.caib.rfhab.back.controller.superadmin;

import java.sql.Timestamp;
import java.util.List;

import javax.ejb.EJB;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.fundaciobit.genapp.common.i18n.I18NException;
import org.fundaciobit.genapp.common.web.form.AdditionalButton;
import org.fundaciobit.genapp.common.web.form.AdditionalButtonStyle;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.SessionAttributes;
import org.springframework.web.servlet.ModelAndView;

import es.caib.rfhab.back.controller.webdb.UnitatController;
import es.caib.rfhab.back.form.webdb.UnitatFilterForm;
import es.caib.rfhab.back.form.webdb.UnitatForm;
import es.caib.rfhab.back.security.LoginInfo;
import es.caib.rfhab.logic.EntitatLogicaService;
import es.caib.rfhab.ejb.SincroUnitatsService;
import es.caib.rfhab.logic.ResultatSincroUnitats;
import es.caib.rfhab.logic.UnitatLogicaService;
import es.caib.rfhab.model.entity.SincroUnitats;
import es.caib.rfhab.model.fields.SincroUnitatsFields;
import es.caib.dir3caib.ws.api.unidad.UnidadWs;
import es.caib.rfhab.pluginsib.dir3caib.Dir3CaibPlugin;

@Controller
@RequestMapping(value = "/superadmin/unitat")
@SessionAttributes(types = { UnitatForm.class, UnitatFilterForm.class })
public class UnitatSuperAdminController extends UnitatController {

	@EJB(mappedName = UnitatLogicaService.JNDI_NAME)
	private UnitatLogicaService unitatLogicaEjb;

	@EJB(mappedName = SincroUnitatsService.JNDI_NAME)
	private SincroUnitatsService sincroUnitatsEjb;

	@EJB(mappedName = EntitatLogicaService.JNDI_NAME)
	private EntitatLogicaService entitatLogicaEjb;

	@Override
	public String getTileForm() {
		return "unitatFormSuperAdmin";
	}

	@Override
	public String getTileList() {
		return "unitatListSuperAdmin";
	}

	@Override
	public UnitatFilterForm getUnitatFilterForm(Integer pagina, ModelAndView mav, HttpServletRequest request)
			throws I18NException {

		UnitatFilterForm unitatFilterForm = super.getUnitatFilterForm(pagina, mav, request);

		if (unitatFilterForm.isNou()) {
			unitatFilterForm.addHiddenField(ARREL);
			unitatFilterForm.addHiddenField(ARRELVERSIO);
			unitatFilterForm.addHiddenField(SUPERIOR);
			unitatFilterForm.addHiddenField(SUPERIORVERSIO);
			unitatFilterForm.addHiddenField(UNITATID);
			unitatFilterForm.addHiddenField(VERSIO);
			unitatFilterForm.addHiddenField(ESTAT);

			unitatFilterForm.setAddButtonVisible(false);
			unitatFilterForm.setDeleteButtonVisible(false);
			unitatFilterForm.setEditButtonVisible(false);
			unitatFilterForm.setViewButtonVisible(false);
			unitatFilterForm.setVisibleMultipleSelection(false);

			unitatFilterForm.addAdditionalButton(new AdditionalButton("fa fa-sync-alt", "unitats.sincronitzar",
					"javascript:confirmarSincroDir3(event);", AdditionalButtonStyle.PRIMARY));
		}

		unitatFilterForm.setAttachedAdditionalJspCode(true);

		return unitatFilterForm;
	}

	@RequestMapping(value = "/sincronitzar", method = RequestMethod.POST)
	public ModelAndView sincronitzar(HttpServletRequest request, HttpServletResponse response)
			throws Exception {
		LoginInfo loginInfo = LoginInfo.getInstance();
		Long entitatId = loginInfo.getEntitatIDActual();
		String codiArrel;
		try {
			codiArrel = entitatId == null ? loginInfo.getCodiDir3Actual()
					: entitatLogicaEjb.findCodiDir3ByEntitatId(entitatId);
		} catch (Exception e) {
			createMessageError(request, "error.sincronitzardir3caib.proces", null, null);
			log.error("No s'ha pogut obtenir el codi DIR3 de l'entitat actual.", e);
			return llistatPaginat(request, response, 1);
		}
		if (codiArrel == null || codiArrel.trim().isEmpty()) {
			createMessageError(request, "error.sincronitzardir3caib.codi.entitat", null, null);
			log.warn("No s'ha pogut iniciar la sincronització DIR3: falta el codi DIR3 de l'entitat actual.");
			return llistatPaginat(request, response, 1);
		}

		if (entitatId == null) {
			long entitatIdTrobada;
			try {
				entitatIdTrobada = entitatLogicaEjb.findEntitatByDir3(codiArrel);
			} catch (Exception e) {
				createMessageError(request, "error.sincronitzardir3caib.proces", null, null);
				log.error("No s'ha pogut resoldre l'entitat associada al codi DIR3 " + codiArrel + ".", e);
				return llistatPaginat(request, response, 1);
			}
			if (entitatIdTrobada <= 0) {
				createMessageError(request, "error.sincronitzardir3caib.codi.entitat", null, null);
				log.warn("No s'ha trobat l'entitat associada al codi DIR3 " + codiArrel + ".");
				return llistatPaginat(request, response, 1);
			}
			entitatId = entitatIdTrobada;
		}

		ResultatSincroUnitats resultat = null;
		boolean mantenimentActivat = false;
		boolean mantenimentAlliberat = true;
		try {
			mantenimentActivat = entitatLogicaEjb.iniciarManteniment(entitatId);
			if (!mantenimentActivat) {
				createMessageWarning(request, "unitats.sincronitzacio.manteniment.actiu", null);
				log.warn("No s'ha iniciat la sincronització DIR3 perquè l'entitat " + entitatId
						+ " ja està en manteniment.");
				return llistatPaginat(request, response, 1);
			}

			log.info("Mode de manteniment activat per a l'entitat " + entitatId + " durant la sincronització DIR3.");
			List<SincroUnitats> sincronitzacions = sincroUnitatsEjb
					.select(SincroUnitatsFields.CODIENTITAT.equal(codiArrel));

			Timestamp dataDarreraSincro = null;
			Timestamp dataPrimeraSincro = null;
			if (sincronitzacions != null) {
				for (SincroUnitats sincronitzacio : sincronitzacions) {
					Timestamp darrera = sincronitzacio.getDataDarreraSincro();
					if (darrera != null && (dataDarreraSincro == null || darrera.after(dataDarreraSincro))) {
						dataDarreraSincro = darrera;
					}
					Timestamp primera = sincronitzacio.getDataPrimeraSincro();
					if (primera != null && (dataPrimeraSincro == null || primera.before(dataPrimeraSincro))) {
						dataPrimeraSincro = primera;
					}
				}
			}

			boolean primeraSincro = sincronitzacions == null || sincronitzacions.isEmpty();
			log.info("Iniciant sincronització DIR3 per " + codiArrel
					+ "; data darrera sincronització=" + dataDarreraSincro
					+ "; data primera sincronització=" + dataPrimeraSincro
					+ "; primera sincronització=" + primeraSincro);
			List<UnidadWs> arbre = new Dir3CaibPlugin().sincronitzar(codiArrel, dataDarreraSincro, dataPrimeraSincro);
			log.info("Resposta DIR3 rebuda per " + codiArrel + ": "
					+ (arbre == null ? "null" : arbre.size()) + " unitats.");
			resultat = unitatLogicaEjb.sincronitzarArbreDir3(arbre, codiArrel, dataPrimeraSincro,
					loginInfo.getUsuariPersona().getUsuariID(), primeraSincro);
		} catch (Exception e) {
			createMessageError(request, "error.sincronitzardir3caib.proces", null, null);
			log.error("Error en el procés de sincronització DIR3 per " + codiArrel + " i entitat " + entitatId + ".", e);
		} finally {
			if (mantenimentActivat) {
				try {
					entitatLogicaEjb.finalitzarManteniment(entitatId);
					log.info("Mode de manteniment desactivat per a l'entitat " + entitatId + ".");
				} catch (Exception e) {
					mantenimentAlliberat = false;
					createMessageError(request, "unitats.sincronitzacio.manteniment.alliberament.error", null, null);
					log.error("No s'ha pogut desactivar el mode de manteniment de l'entitat " + entitatId + ".", e);
				}
			}
		}

		if (resultat != null && mantenimentAlliberat) {
			if (resultat.isCalRevisio()) {
				createMessageWarning(request, "unitats.sincronitzacio.completada.avisos", null);
			} else {
				createMessageSuccess(request, "unitats.sincronitzacio.completada", null);
			}
		}
		ModelAndView llistat = llistatPaginat(request, response, 1);
		if (resultat != null && resultat.isCalRevisio() && llistat != null) {
			llistat.addObject("unitatSincroObservacions", resultat.getObservacions());
		}
		return llistat;
	}

}
