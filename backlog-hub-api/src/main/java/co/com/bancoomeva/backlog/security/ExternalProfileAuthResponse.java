package co.com.bancoomeva.backlog.security;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

public class ExternalProfileAuthResponse {

    @JsonProperty("Mensaje")
    private Mensaje mensaje;

    public Mensaje getMensaje() {
        return mensaje;
    }

    public void setMensaje(Mensaje mensaje) {
        this.mensaje = mensaje;
    }

    public static class Mensaje {

        private String codigoMensaje;
        private String tipoMensaje;
        private ValidateUserResponse validateUserResponse;

        public String getCodigoMensaje() {
            return codigoMensaje;
        }

        public void setCodigoMensaje(String codigoMensaje) {
            this.codigoMensaje = codigoMensaje;
        }

        public String getTipoMensaje() {
            return tipoMensaje;
        }

        public void setTipoMensaje(String tipoMensaje) {
            this.tipoMensaje = tipoMensaje;
        }

        public ValidateUserResponse getValidateUserResponse() {
            return validateUserResponse;
        }

        public void setValidateUserResponse(
                ValidateUserResponse validateUserResponse) {

            this.validateUserResponse = validateUserResponse;
        }

        public static class ValidateUserResponse {

            @JsonProperty("return")
            private ReturnData returnData;

            public ReturnData getReturnData() {
                return returnData;
            }

            public void setReturnData(ReturnData returnData) {
                this.returnData = returnData;
            }

            public static class ReturnData {

                private String authorized;
                private String id;
                private String name;
                private String mail;
                private String userId;
                private List<Application> applications;

                public String getAuthorized() {
                    return authorized;
                }

                public void setAuthorized(String authorized) {
                    this.authorized = authorized;
                }

                public String getId() {
                    return id;
                }

                public void setId(String id) {
                    this.id = id;
                }

                public String getName() {
                    return name;
                }

                public void setName(String name) {
                    this.name = name;
                }

                public String getMail() {
                    return mail;
                }

                public void setMail(String mail) {
                    this.mail = mail;
                }

                public String getUserId() {
                    return userId;
                }

                public void setUserId(String userId) {
                    this.userId = userId;
                }

                public List<Application> getApplications() {
                    return applications;
                }

                public void setApplications(
                        List<Application> applications) {

                    this.applications = applications;
                }

                public static class Application {

                    private String name;
                    private List<Role> roles;

                    public String getName() {
                        return name;
                    }

                    public void setName(String name) {
                        this.name = name;
                    }

                    public List<Role> getRoles() {
                        return roles;
                    }

                    public void setRoles(List<Role> roles) {
                        this.roles = roles;
                    }

                    public static class Role {

                        private String name;

                        public String getName() {
                            return name;
                        }

                        public void setName(String name) {
                            this.name = name;
                        }
                    }
                }
            }
        }
    }
}