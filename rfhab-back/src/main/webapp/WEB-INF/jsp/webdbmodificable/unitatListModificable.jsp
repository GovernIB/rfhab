<script>
	$(document).ready(function() {
		document.getElementById('FilterDiv').style.display = 'inherit'; 
		document.getElementById('FilterButton').style.display = 'none';
	});
</script>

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