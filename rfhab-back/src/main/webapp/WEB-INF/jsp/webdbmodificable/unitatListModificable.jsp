<script>
	$(document).ready(function() {
		document.getElementById('FilterDiv').style.display = 'inherit'; 
		document.getElementById('FilterButton').style.display = 'none';
	});

	function confirmarSincroDir3(event) {
		if (event) {
			event.preventDefault();
		}
		if (!window.confirm(document.getElementById('unitat-sincro-confirmacio').textContent)) {
			return false;
		}
		document.body.setAttribute('aria-busy', 'true');
		document.getElementById('unitat-sincro-overlay').style.display = 'flex';
		var form = document.createElement('form');
		form.id = 'unitat-sincro-post-form';
		form.method = 'post';
		form.action = document.getElementById('unitat-sincro-form-config').getAttribute('data-submit-url');
		form.style.display = 'none';
		document.body.appendChild(form);
		form.submit();
		return false;
	}

	window.addEventListener('pageshow', function() {
		document.body.removeAttribute('aria-busy');
		document.getElementById('unitat-sincro-overlay').style.display = 'none';
		var form = document.getElementById('unitat-sincro-post-form');
		if (form && form.parentNode) {
			form.parentNode.removeChild(form);
		}
	});

	function mostrarEstatCopiaSincro(idMissatge) {
		document.getElementById('unitat-sincro-accions-estat').textContent =
			document.getElementById(idMissatge).textContent;
	}

	function copiarResultatSincro() {
		var text = obtenirTextResultatSincro();
		if (navigator.clipboard && window.isSecureContext) {
			navigator.clipboard.writeText(text).then(function() {
				mostrarEstatCopiaSincro('unitat-sincro-copiat');
			}, function() {
				copiarResultatSincroLegacy(text);
			});
			return;
		}
		copiarResultatSincroLegacy(text);
	}

	function copiarResultatSincroLegacy(text) {
		var textarea = document.createElement('textarea');
		textarea.value = text;
		textarea.setAttribute('readonly', '');
		textarea.style.position = 'fixed';
		textarea.style.left = '-9999px';
		document.body.appendChild(textarea);
		textarea.select();
		var copiat = false;
		try {
			copiat = document.execCommand('copy');
		} catch (e) {
			copiat = false;
		} finally {
			document.body.removeChild(textarea);
		}
		mostrarEstatCopiaSincro(copiat ? 'unitat-sincro-copiat' : 'unitat-sincro-copia-error');
	}

	function descarregarResultatSincro() {
		var text = obtenirTextResultatSincro();
		var fitxer = new Blob([text], { type: 'text/plain;charset=utf-8' });
		var url = window.URL.createObjectURL(fitxer);
		var enllac = document.createElement('a');
		enllac.href = url;
		enllac.download = 'sincronitzacio-dir3.txt';
		document.body.appendChild(enllac);
		enllac.click();
		document.body.removeChild(enllac);
		window.setTimeout(function() {
			window.URL.revokeObjectURL(url);
		}, 0);
		mostrarEstatCopiaSincro('unitat-sincro-descarregat');
	}

	function obtenirTextResultatSincro() {
		var text = document.getElementById('unitat-sincro-resultat-text').textContent;
		var llocsPerRevisar = document.getElementById('unitat-sincro-resultat-llocs-text');
		if (llocsPerRevisar && llocsPerRevisar.textContent.trim()) {
			text += '\n\n' + llocsPerRevisar.textContent.trim();
		}
		return text;
	}
</script>

<fmt:message key="unitats.sincronitzacio.confirmacio" var="unitatSincroConfirmacio">
	<fmt:param value="${unitatSincroCodiArrel}" />
</fmt:message>
<fmt:message key="unitats.sincronitzacio.enproces" var="unitatSincroEnProces" />
<c:url var="unitatSincroUrl" value="/superadmin/unitat/sincronitzar" />
<span id="unitat-sincro-confirmacio" class="d-none"><c:out value="${unitatSincroConfirmacio}" /></span>
<span id="unitat-sincro-form-config" class="d-none"
	  data-submit-url="<c:out value='${unitatSincroUrl}' />"></span>
<div id="unitat-sincro-overlay" role="status" aria-live="assertive"
	 style="display:none; position:fixed; z-index:2000; top:0; right:0; bottom:0; left:0; background:rgba(0,0,0,.55); align-items:center; justify-content:center;">
	<div style="background:#fff; border-radius:.25rem; padding:2rem; text-align:center; min-width:16rem;">
		<div aria-hidden="true"
			 style="display:inline-block; width:3rem; height:3rem; border:.35rem solid #dee2e6; border-top-color:#007bff; border-radius:50%; animation:unitatSincroSpin .8s linear infinite;"></div>
		<p class="mb-0 mt-3"><c:out value="${unitatSincroEnProces}" /></p>
	</div>
</div>
<style>
	@keyframes unitatSincroSpin { to { transform: rotate(360deg); } }
</style>

<c:if test="${not empty unitatSincroObservacions}">
	<div id="unitat-sincro-resultat-modal" class="modal fade" tabindex="-1" role="dialog"
		 aria-labelledby="unitat-sincro-resultat-titol" aria-hidden="true">
		<div class="modal-dialog modal-lg" role="document">
			<div class="modal-content">
				<div class="modal-header">
					<h5 id="unitat-sincro-resultat-titol" class="modal-title">
						<fmt:message key="unitats.sincronitzacio.resultat.titol" />
					</h5>
					<button type="button" class="close" data-dismiss="modal" aria-label="<fmt:message key='acceptar' />">
						<span aria-hidden="true">&times;</span>
					</button>
				</div>
				<div class="modal-body">
					<c:if test="${not empty unitatSincroLlocsPerRevisar}">
						<div class="alert alert-warning" role="note">
							<strong><fmt:message key="unitats.sincronitzacio.llocs.revisar.titol" /></strong>
							<p class="mb-2"><fmt:message key="unitats.sincronitzacio.llocs.revisar.descripcio" /></p>
							<div class="table-responsive">
								<table class="table table-sm table-warning table-bordered mb-3">
									<thead>
										<tr>
											<th scope="col"><fmt:message key="unitats.sincronitzacio.llocs.codi" /></th>
											<th scope="col"><fmt:message key="unitats.sincronitzacio.llocs.nom" /></th>
											<th scope="col"><fmt:message key="unitats.sincronitzacio.llocs.unitat.anterior" /></th>
											<th scope="col"><fmt:message key="unitats.sincronitzacio.llocs.unitat.assignada" /></th>
											<th scope="col"><fmt:message key="unitats.sincronitzacio.llocs.editar" /></th>
										</tr>
									</thead>
									<tbody>
										<c:forEach var="llocRevisio" items="${unitatSincroLlocsPerRevisar}">
											<c:url var="llocRevisioEditUrl" value="/admin/lloc/${llocRevisio.llocId}/edit" />
											<tr>
												<td><c:out value="${llocRevisio.codiLlocPropi}" /></td>
												<td><c:out value="${llocRevisio.nom}" /></td>
												<td><c:out value="${llocRevisio.unitatAnterior}" /></td>
												<td><c:out value="${llocRevisio.unitatNova}" /></td>
												<td>
													<a class="btn btn-sm btn-warning" href="<c:out value='${llocRevisioEditUrl}' />">
														<fmt:message key="unitats.sincronitzacio.llocs.editar" />
													</a>
												</td>
											</tr>
										</c:forEach>
									</tbody>
								</table>
							</div>
						</div>
					</c:if>
					<pre id="unitat-sincro-resultat-text" class="mb-0" style="white-space: pre-wrap; overflow-wrap: anywhere;"><c:out value="${unitatSincroObservacions}" /></pre>
					<c:if test="${not empty unitatSincroLlocsPerRevisar}">
						<pre id="unitat-sincro-resultat-llocs-text" class="d-none"><fmt:message key="unitats.sincronitzacio.llocs.revisar.titol" />
<c:forEach var="llocRevisio" items="${unitatSincroLlocsPerRevisar}"><fmt:message key="unitats.sincronitzacio.llocs.codi" />: <c:out value="${llocRevisio.codiLlocPropi}" />; <fmt:message key="unitats.sincronitzacio.llocs.nom" />: <c:out value="${llocRevisio.nom}" />; <fmt:message key="unitats.sincronitzacio.llocs.unitat.anterior" />: <c:out value="${llocRevisio.unitatAnterior}" />; <fmt:message key="unitats.sincronitzacio.llocs.unitat.assignada" />: <c:out value="${llocRevisio.unitatNova}" />
</c:forEach></pre>
					</c:if>
				</div>
				<div class="modal-footer">
					<fmt:message key="unitats.sincronitzacio.copiat" var="unitatSincroCopiat" />
					<fmt:message key="unitats.sincronitzacio.copia.error" var="unitatSincroCopiaError" />
					<fmt:message key="unitats.sincronitzacio.descarregat" var="unitatSincroDescarregat" />
					<button type="button" class="btn btn-outline-primary" onclick="copiarResultatSincro();">
						<fmt:message key="unitats.sincronitzacio.copiar" />
					</button>
					<button type="button" class="btn btn-outline-primary" onclick="descarregarResultatSincro();">
						<fmt:message key="unitats.sincronitzacio.descarregar" />
					</button>
					<span id="unitat-sincro-accions-estat" class="mr-auto" role="status" aria-live="polite"></span>
					<span id="unitat-sincro-copiat" class="d-none"><c:out value="${unitatSincroCopiat}" /></span>
					<span id="unitat-sincro-copia-error" class="d-none"><c:out value="${unitatSincroCopiaError}" /></span>
					<span id="unitat-sincro-descarregat" class="d-none"><c:out value="${unitatSincroDescarregat}" /></span>
					<button type="button" class="btn btn-secondary" data-dismiss="modal">
						<fmt:message key="acceptar" />
					</button>
				</div>
			</div>
		</div>
	</div>
	<script>
		$(document).ready(function() {
			$('#unitat-sincro-resultat-modal').modal('show');
		});
	</script>
</c:if>