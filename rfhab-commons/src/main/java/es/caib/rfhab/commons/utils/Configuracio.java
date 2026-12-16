package es.caib.rfhab.commons.utils;

import org.apache.log4j.Logger;
import java.io.File;
import java.io.FileReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.Properties;

/**
 * 
 * @author jagarcia
 * @author jpou
 * 
 */
public class Configuracio implements Constants {

    private static final Logger LOG = Logger.getLogger(Configuracio.class);
    private static final String DEFAULT_ENTITAT_PROPERTY = RFHAB_PROPERTY_BASE + "defaultentitat";

    private static Properties appProperties;

    private static Properties appSystemProperties;

    public static Properties getAppProperties() {
        if (appProperties == null) {
            appProperties = loadPropertiesFromKey(Constants.RFHAB_PROPERTY_BASE + "properties");
        }
        return appProperties;
    }

    public static Properties getAppSystemProperties() {
        if (appSystemProperties == null) {
            appSystemProperties = loadPropertiesFromKey(Constants.RFHAB_PROPERTY_BASE + "system.properties");
        }
        return appSystemProperties;
    }

    private static Properties loadPropertiesFromKey(String key) {
        String propertyFileName = System.getProperty(key);

        if (propertyFileName == null) {
            String msg = "No existeix la propietat: " + key
                    + " al fitxer standalone. S'hauria d'incloure aquesta propietat a l'etiqueta <system-properties> del fitxer standalone.";
            throw new RuntimeException(msg);
        }

        if (propertyFileName.trim().length() == 0) {
            String msg = "La propietat: " + key
                    + " del fitxer standalone no té valor. Se li ha de posar el fitxer corresponent a la propietat al fitxer standalone";
            throw new RuntimeException(msg);
        }

        File file = new File(propertyFileName);

        if (!file.exists()) {
            throw new RuntimeException("La propietat: " + key
                    + " del fitxer standalone apunta a un fitxer que no existeix (" + propertyFileName + ")");
        }

        try (Reader reader = new FileReader(file, StandardCharsets.UTF_8)) {
            Properties prop = new Properties();
            prop.load(reader);
            return prop;
        } catch (Exception e) {
            throw new RuntimeException("La propietat: " + key + " del fitxer standalone apunta a un fitxer("
                    + propertyFileName + ") que no es pot llegir:" + e.getMessage(), e);
        }
    }

    private static Long getLongAppProperty(String key) {
        String value = getAppProperties().getProperty(key);
        Long valueLong = null;
        if (value != null) {
            try {
                valueLong = Long.parseLong(value);
            } catch (Exception e) {
                LOG.error("Error parsing long value for key " + key, e);
            }
        }

        return valueLong;

    }

    private static int getIntAppSystemProperty(String key, int defaultValue) {
        String value = getAppSystemProperties().getProperty(key);
        if (value == null || value.trim().isEmpty()) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(value.trim());
        } catch (Exception e) {
            LOG.error("Error parsing int value for key " + key + ". Using default value " + defaultValue, e);
            return defaultValue;
        }
    }

    private static boolean getBooleanAppSystemProperty(String key, boolean defaultValue) {
        String value = getAppSystemProperties().getProperty(key);
        if (value == null || value.trim().isEmpty()) {
            return defaultValue;
        }
        return Boolean.parseBoolean(value.trim());
    }

    public static Properties getSystemAndFileProperties() {
        Properties properties = new Properties();
        properties.putAll(System.getProperties());
        properties.putAll(getAppSystemProperties());
        properties.putAll(getAppProperties());
        return properties;
    }

    public static boolean isDesenvolupament() {

        return "true".equalsIgnoreCase(getAppProperties().getProperty(RFHAB_PROPERTY_BASE + "development"));
    }

    public static boolean isCAIB() {
        return "true".equalsIgnoreCase(getAppProperties().getProperty(RFHAB_PROPERTY_BASE + "iscaib"));
    }

    public static boolean getAmagarAssistentTramits() {
        return "true".equalsIgnoreCase(
                getAppProperties().getProperty(RFHAB_PROPERTY_BASE + "amagarAssistentTramits", "false"));
    }

    public static String getAppEmail() {
        return getAppProperties().getProperty(RFHAB_PROPERTY_BASE + "email.from");
    }

    public static String getAppName() {
        return getAppProperties().getProperty(RFHAB_PROPERTY_BASE + "name", "RFHab");
    }

    public static String getFrontUrl() {
        return getAppProperties().getProperty(RFHAB_PROPERTY_BASE + "url.front");
    }

    public static String getBackUrl() {
        return getAppProperties().getProperty(RFHAB_PROPERTY_BASE + "url.back");
    }

    public static String getAjudaViaTelefon() {
        return getAppProperties().getProperty(RFHAB_PROPERTY_BASE + "ajuda.viatelefon");
    }

    public static String getAjudaViaWeb() {
        return getAppProperties().getProperty(RFHAB_PROPERTY_BASE + "ajuda.viaweb");
    }

    public static String getAjudaViaEmail() {
        return getAppProperties().getProperty(RFHAB_PROPERTY_BASE + "ajuda.viaemail");
    }

    public static String getDefaultLanguage() {
        return getAppProperties().getProperty(RFHAB_PROPERTY_BASE + "defaultlanguage", "ca");
    }

    public static byte[] getEncryptKey() {
        return getAppProperties().getProperty(RFHAB_PROPERTY_BASE + "encryptkey", "0123456789123456")
                .getBytes(StandardCharsets.UTF_8);
    }

    public static String getDefaultEntitat() {
        String defaultEntitat = getDefaultEntitatProperty();
        return defaultEntitat == null ? "1" : defaultEntitat;
    }

    public static String getDefaultEntitatConfigurada() {
        String defaultEntitat = getDefaultEntitatProperty();
        if (defaultEntitat == null || defaultEntitat.trim().isEmpty()) {
            throw new IllegalStateException("No s'ha definit la propietat '" + DEFAULT_ENTITAT_PROPERTY + "'");
        }
        return defaultEntitat;
    }

    public static String getUnitatsSincronitzacioCodiArrel() {
        String codiArrel = getAppProperties()
                .getProperty(RFHAB_PROPERTY_BASE + "unitats.sincronitzacio.codiarrel");
        return codiArrel == null || codiArrel.trim().isEmpty() ? null : codiArrel.trim();
    }

    private static String getDefaultEntitatProperty() {
        return getAppProperties().getProperty(DEFAULT_ENTITAT_PROPERTY);
    }

    public static boolean isCreateNewUserRoleUserWithDefaultEntitatAndActiu() {
        return "true".equalsIgnoreCase(getAppProperties()
                .getProperty(RFHAB_PROPERTY_BASE + "newuser.roleuser.defaultentitatiactiu", "true"));
    }

    public static Long getMaxUploadSizeInBytes() {
        return getLongAppProperty(RFHAB_PROPERTY_BASE + "maxuploadsizeinbytes");
    }

    public static Long getMaxFitxerAdaptatSizeInBytes() {
        return getLongAppProperty(RFHAB_PROPERTY_BASE + "maxfitxeradaptatsizeinbytes");
    }

    public static File getFilesDirectory() {
        String path = getAppSystemProperties().getProperty(RFHAB_PROPERTY_BASE + "filesdirectory");
        if (path == null) {
            throw new RuntimeException("No existeix la propietat '" + RFHAB_PROPERTY_BASE + "filesdirectory'"
                    + " al fitxer " + System.getProperty(RFHAB_PROPERTY_BASE + "system.properties")
                    + ". S'hauria d'anar al fitxer " + System.getProperty(RFHAB_PROPERTY_BASE + "system.properties")
                    + " i incloure la propietat '" + RFHAB_PROPERTY_BASE
                    + "filesdirectory'" + " amb una ruta al directori on l'aplició gestionara els fitxers.");
        }

        if (path.isEmpty()) {
            throw new RuntimeException("No s'ha definit la propietat '" + RFHAB_PROPERTY_BASE + "filesdirectory'"
                    + " al fitxer " + System.getProperty(RFHAB_PROPERTY_BASE + "system.properties")
                    + ". S'hauria d'anar al fitxer " + System.getProperty(RFHAB_PROPERTY_BASE + "system.properties")
                    + " i donar valor a la propietat '" + RFHAB_PROPERTY_BASE + "filesdirectory'"
                    + " amb una ruta al directori on l'aplició gestionara els fitxers.");
        }

        File filesFolder = new File(path);

        if (!filesFolder.exists()) {
            throw new RuntimeException("El directori indicat a la propietat '" + RFHAB_PROPERTY_BASE
                    + ".filesdirectory'" + " del fitxer "
                    + System.getProperty(RFHAB_PROPERTY_BASE + "system.properties")
                    + " no existeix. S'hauria de modificar la ruta indicada per la d'un directori existent, o crear un directori amb la ruta: "
                    + path);
        }

        if (!filesFolder.isDirectory()) {
            throw new RuntimeException("El directori indicat a la propietat '" + RFHAB_PROPERTY_BASE
                    + ".filesdirectory'" + " del fitxer "
                    + System.getProperty(RFHAB_PROPERTY_BASE + "system.properties")
                    + " no es un directori, probablement es tracti d'un fitxer. S'hauria de modificar la ruta indicada per la d'un directori existent.");
        }

        if (!filesFolder.canWrite()) {
            throw new RuntimeException("El directori indicat a la propietat '" + RFHAB_PROPERTY_BASE
                    + ".filesdirectory'" + " del fitxer "
                    + System.getProperty(RFHAB_PROPERTY_BASE + "system.properties")
                    + " es un directori sense permisos d'escriptura. S'haurien de donar permisos d'escriptura al directori, o canviar la ruta a un directori amb permisos.");
        }
        return new File(path);

    }

    public static String getFileSystemManager() {
        return getAppProperties().getProperty(RFHAB_PROPERTY_BASE + "filesystemmanagerclass");
    }

    public static String getRolsacEndpoint() {
        return getAppSystemProperties().getProperty(RFHAB_PROPERTY_BASE + "rolsac.endpoint");
    }

    public static String getRolsacUsername() {
        return getAppSystemProperties().getProperty(RFHAB_PROPERTY_BASE + "rolsac.usuari");
    }

    public static String getRolsacPassword() {
        return getAppSystemProperties().getProperty(RFHAB_PROPERTY_BASE + "rolsac.contrasenya");
    }

    public static long getRolsacCacheTtl() {
        String value = getAppSystemProperties().getProperty(RFHAB_PROPERTY_BASE + "rolsac.catxe.ttl");
        return value != null ? Long.parseLong(value) : 1000L * 60 * 60 * 24;
    }

    public static String getDir3CaibEndpoint() {
        return getAppSystemProperties().getProperty(RFHAB_PROPERTY_BASE + "dir3caib.endpoint");
    }

    public static String getDir3CaibUsername() {
        return getAppSystemProperties().getProperty(RFHAB_PROPERTY_BASE + "dir3caib.usuari");
    }

    public static String getDir3CaibPassword() {
        return getAppSystemProperties().getProperty(RFHAB_PROPERTY_BASE + "dir3caib.contrasenya");
    }

    public static String getSistramitEndpoint() {
        return getAppSystemProperties().getProperty(RFHAB_PROPERTY_BASE + "sistramit.url");
    }

    public static String getSistramitUser() {
        return getAppSystemProperties().getProperty(RFHAB_PROPERTY_BASE + "sistramit.usuari");
    }

    public static String getSistramitPassword() {
        return getAppSystemProperties().getProperty(RFHAB_PROPERTY_BASE + "sistramit.contrasenya");
    }

    public static String getSistramitEndpoint(Properties properties) {
        return properties.getProperty(RFHAB_PROPERTY_BASE + "sistramit.url");
    }

    public static String getSistramitUser(Properties properties) {
        return properties.getProperty(RFHAB_PROPERTY_BASE + "sistramit.usuari");
    }

    public static String getSistramitPassword(Properties properties) {
        return properties.getProperty(RFHAB_PROPERTY_BASE + "sistramit.contrasenya");
    }

    public static String getCarregadorMassiuEndpoint() {
        return getAppSystemProperties().getProperty(CARREGADORMASSIU_PROPERTY_BASE + "url");
    }

    public static String getCarregadorMassiuUser() {
        return getAppSystemProperties().getProperty(CARREGADORMASSIU_PROPERTY_BASE + "usuari");
    }

    public static String getCarregadorMassiuPassword() {
        return getAppSystemProperties().getProperty(CARREGADORMASSIU_PROPERTY_BASE + "contrasenya");
    }

    public static String getCarregadorMassiuUsuariId() {
        return getAppSystemProperties().getProperty(CARREGADORMASSIU_PROPERTY_BASE + "usuaricarregadorid");
    }

    public static String getCarregadorMassiuEntitatId() {
        return getAppSystemProperties().getProperty(CARREGADORMASSIU_PROPERTY_BASE + "entitatcarregadorid");
    }

    public static String getCarregadorMassiuEndpoint(Properties properties) {
        return properties.getProperty(CARREGADORMASSIU_PROPERTY_BASE + "url");
    }

    public static String getCarregadorMassiuUser(Properties properties) {
        return properties.getProperty(CARREGADORMASSIU_PROPERTY_BASE + "usuari");
    }

    public static String getCarregadorMassiuPassword(Properties properties) {
        return properties.getProperty(CARREGADORMASSIU_PROPERTY_BASE + "contrasenya");
    }

    public static String getCarregadorMassiuUsuariId(Properties properties) {
        return properties.getProperty(CARREGADORMASSIU_PROPERTY_BASE + "usuaricarregadorid");
    }

    public static String getCarregadorMassiuEntitatId(Properties properties) {
        return properties.getProperty(CARREGADORMASSIU_PROPERTY_BASE + "entitatcarregadorid");
    }

    public static String getHabilitacioCopiaAutenticaCodi() {
        return getAppProperties().getProperty(RFHAB_PROPERTY_BASE + "habilitacio.copiaautenticacodi");
    }

    public static int getArxiuTancamentExpedientsSchedulerHora() {
        final int defaultValue = ARXIU_TANCAMENT_EXPEDIENTS_SCHEDULER_HORA_DEFECTE;
        int value = getIntAppSystemProperty(RFHAB_PROPERTY_BASE + "arxiu.tancarexpedient.scheduler.hora", defaultValue);
        if (value < 0 || value > 23) {
            LOG.warn("Hora de scheduler fora de rang [0..23] (" + value + "), emprant valor per defecte "
                    + defaultValue);
            return defaultValue;
        }
        return value;
    }

    public static int getArxiuTancamentExpedientsSchedulerNhores() {
        final int defaultValue = ARXIU_TANCAMENT_EXPEDIENTS_SCHEDULER_NHORES_DEFECTE;
        int value = getIntAppSystemProperty(RFHAB_PROPERTY_BASE + "arxiu.tancarexpedient.scheduler.nhores",
                defaultValue);
        if (value < 1 || value > 24) {
            LOG.warn("Nombre d'hores de scheduler fora de rang [1..24] (" + value + "), emprant valor per defecte "
                    + defaultValue);
            return defaultValue;
        }
        return value;
    }

    public static int getArxiuTancamentExpedientsMaxReintents() {
        final int defaultValue = ARXIU_TANCAMENT_EXPEDIENTS_MAX_REINTENTS_DEFECTE;
        int value = getIntAppSystemProperty(RFHAB_PROPERTY_BASE + "arxiu.tancarexpedient.scheduler.maxreintents",
                defaultValue);
        if (value < 1) {
            LOG.warn("Màxim de reintents invàlid (" + value + "), emprant valor per defecte " + defaultValue);
            return defaultValue;
        }
        return value;
    }

    public static int getArxiuTancamentExpedientsDiesReintent() {
        final int defaultValue = ARXIU_TANCAMENT_EXPEDIENTS_DIES_REINTENT_DEFECTE;
        int value = getIntAppSystemProperty(RFHAB_PROPERTY_BASE + "arxiu.tancarexpedient.scheduler.diesreintent",
                defaultValue);
        if (value < 0) {
            LOG.warn("Dies entre reintents invàlid (" + value + "), emprant valor per defecte " + defaultValue);
            return defaultValue;
        }
        return value;
    }

    public static boolean isArxiuTancamentExpedientsSchedulerActiu() {
        return getBooleanAppSystemProperty(RFHAB_PROPERTY_BASE + "arxiu.tancarexpedient.scheduler.actiu", true);
    }

    public static String getAppSystemProperty(String key) {
        return getAppSystemProperties().getProperty(key);
    }

    public static String getAppProperty(String key) {
        return getAppProperties().getProperty(key);
    }
}
