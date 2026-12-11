package es.caib.rfhab.back.utils;

import java.io.IOException;
import java.io.PrintWriter;

import javax.servlet.http.HttpServletResponse;

import org.fundaciobit.genapp.common.web.i18n.I18NUtils;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.web.util.HtmlUtils;

public final class EntitatMantenimentResponse {

	private EntitatMantenimentResponse() {
	}

	public static void escriure(HttpServletResponse response, String titleKey, String messageKey) throws IOException {
		response.setStatus(HttpServletResponse.SC_SERVICE_UNAVAILABLE);
		response.setContentType("text/html;charset=UTF-8");
		response.setHeader("Cache-Control", "no-store");

		PrintWriter writer = response.getWriter();
		writer.write("<!DOCTYPE html><html lang=\"");
		writer.write(HtmlUtils.htmlEscape(LocaleContextHolder.getLocale().getLanguage()));
		writer.write("\"><head><meta charset=\"UTF-8\"><meta name=\"viewport\" content=\"width=device-width, initial-scale=1\">");
		writer.write("<title>");
		writer.write(HtmlUtils.htmlEscape(I18NUtils.tradueix(titleKey)));
		writer.write("</title></head><body><main><h1>");
		writer.write(HtmlUtils.htmlEscape(I18NUtils.tradueix(titleKey)));
		writer.write("</h1><p>");
		writer.write(HtmlUtils.htmlEscape(I18NUtils.tradueix(messageKey)));
		writer.write("</p></main></body></html>");
		response.flushBuffer();
	}
}
