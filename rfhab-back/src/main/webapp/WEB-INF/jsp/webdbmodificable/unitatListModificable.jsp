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
</script>

<fmt:message key="unitats.sincronitzacio.confirmacio" var="unitatSincroConfirmacio" />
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
					<pre class="mb-0" style="white-space: pre-wrap; overflow-wrap: anywhere;"><c:out value="${unitatSincroObservacions}" /></pre>
				</div>
				<div class="modal-footer">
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