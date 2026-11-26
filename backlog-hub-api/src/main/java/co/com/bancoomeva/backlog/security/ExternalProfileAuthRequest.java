package co.com.bancoomeva.backlog.security;

public class ExternalProfileAuthRequest {

    private String idInvoker;
    private String invokerAction;
    private String invokerDateTime;
    private String canal;
    private String ipTransaccion;
    private String invokerLocation;
    private String idAppProcess;
    private String directory;
    private String userName;
    private String password;
    private String applicacionBuscada;
    private String validaAplicacion;
    private String identificacion;

    public String getIdInvoker() {
        return idInvoker;
    }

    public void setIdInvoker(String idInvoker) {
        this.idInvoker = idInvoker;
    }

    public String getInvokerAction() {
        return invokerAction;
    }

    public void setInvokerAction(String invokerAction) {
        this.invokerAction = invokerAction;
    }

    public String getInvokerDateTime() {
        return invokerDateTime;
    }

    public void setInvokerDateTime(String invokerDateTime) {
        this.invokerDateTime = invokerDateTime;
    }

    public String getCanal() {
        return canal;
    }

    public void setCanal(String canal) {
        this.canal = canal;
    }

    public String getIpTransaccion() {
        return ipTransaccion;
    }

    public void setIpTransaccion(String ipTransaccion) {
        this.ipTransaccion = ipTransaccion;
    }

    public String getInvokerLocation() {
        return invokerLocation;
    }

    public void setInvokerLocation(String invokerLocation) {
        this.invokerLocation = invokerLocation;
    }

    public String getIdAppProcess() {
        return idAppProcess;
    }

    public void setIdAppProcess(String idAppProcess) {
        this.idAppProcess = idAppProcess;
    }

    public String getDirectory() {
        return directory;
    }

    public void setDirectory(String directory) {
        this.directory = directory;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getApplicacionBuscada() {
        return applicacionBuscada;
    }

    public void setApplicacionBuscada(String applicacionBuscada) {
        this.applicacionBuscada = applicacionBuscada;
    }

    public String getValidaAplicacion() {
        return validaAplicacion;
    }

    public void setValidaAplicacion(String validaAplicacion) {
        this.validaAplicacion = validaAplicacion;
    }

    public String getIdentificacion() {
        return identificacion;
    }

    public void setIdentificacion(String identificacion) {
        this.identificacion = identificacion;
    }
}