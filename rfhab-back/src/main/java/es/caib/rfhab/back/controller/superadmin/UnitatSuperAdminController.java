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
import org.springframework.web.bind.annotation.SessionAttributes;
import org.springframework.web.servlet.ModelAndView;

import es.caib.rfhab.back.controller.webdb.UnitatController;
import es.caib.rfhab.back.form.webdb.UnitatFilterForm;
import es.caib.rfhab.back.form.webdb.UnitatForm;
import es.caib.rfhab.back.security.LoginInfo;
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

			unitatFilterForm.addAdditionalButton(new AdditionalButton("fa fa-repeat", "unitats.sincronitzar",
					"/superadmin/unitat/sincronitzar", AdditionalButtonStyle.PRIMARY));
		}

		unitatFilterForm.setAttachedAdditionalJspCode(true);

		return unitatFilterForm;
	}

	@RequestMapping(value = "/sincronitzar")
	public ModelAndView sincronitzar(HttpServletRequest request, HttpServletResponse response)
			throws Exception {
		LoginInfo loginInfo = LoginInfo.getInstance();
		String codiArrel = loginInfo.getCodiDir3Actual();
		if (codiArrel == null || codiArrel.trim().isEmpty()) {
			createMessageError(request, "error.sincronitzardir3caib.codi.entitat", null, null);
			log.warn("No s'ha pogut iniciar la sincronització DIR3: falta el codi DIR3 de l'entitat actual.");
			return llistatPaginat(request, response, 1);
		}

		ResultatSincroUnitats resultat;
		try {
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
			String missatge = createMessageError(request, "error.sincronitzardir3caib.proces", null, null);
			log.error("Error en el procés de sincronització DIR3 per " + codiArrel + ": " + missatge, e);
			return llistatPaginat(request, response, 1);
		}

		if (resultat.isCalRevisio()) {
			createMessageWarning(request, "unitats.sincronitzacio.completada.avisos", null);
		} else {
			createMessageSuccess(request, "unitats.sincronitzacio.completada", null);
		}
		ModelAndView llistat = llistatPaginat(request, response, 1);
		if (resultat.isCalRevisio() && llistat != null) {
			llistat.addObject("unitatSincroObservacions", resultat.getObservacions());
		}
		return llistat;
	}

}
