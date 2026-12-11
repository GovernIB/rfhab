package es.caib.rfhab.back.security;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.log4j.Logger;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

import es.caib.rfhab.back.utils.EntitatMantenimentResponse;
import es.caib.rfhab.commons.utils.Constants;
import es.caib.rfhab.logic.EntitatLogicaService;

public class EntitatMantenimentInterceptor implements HandlerInterceptor {

	private static final Logger log = Logger.getLogger(EntitatMantenimentInterceptor.class);

	private final EntitatLogicaService entitatLogicaEjb;

	public EntitatMantenimentInterceptor(EntitatLogicaService entitatLogicaEjb) {
		this.entitatLogicaEjb = entitatLogicaEjb;
	}

	@Override
	public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		if (authentication == null || !authentication.isAuthenticated()
				|| !(authentication.getDetails() instanceof LoginInfo)) {
			return true;
		}

		LoginInfo loginInfo = (LoginInfo) authentication.getDetails();
		if (loginInfo.getRoles().contains(Constants.ROLE_SUPER)) {
			return true;
		}

		Long entitatId = loginInfo.getEntitatIDActual();
		if (entitatId == null || entitatId <= 0) {
			return true;
		}

		try {
			if (!entitatLogicaEjb.isManteniment(entitatId)) {
				return true;
			}
		} catch (Exception e) {
			log.error("No s'ha pogut comprovar el mode de manteniment de l'entitat " + entitatId + ".", e);
			EntitatMantenimentResponse.escriure(response, "entitat.manteniment.titol",
					"entitat.manteniment.noverificat");
			return false;
		}

		log.info("Petició aturada perquè l'entitat " + entitatId + " està en manteniment.");
		EntitatMantenimentResponse.escriure(response, "entitat.manteniment.titol", "entitat.manteniment.missatge");
		return false;
	}

	@Override
	public void postHandle(HttpServletRequest request, HttpServletResponse response, Object handler,
			ModelAndView modelAndView) throws Exception {
	}

	@Override
	public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler,
			Exception ex) throws Exception {
	}
}
