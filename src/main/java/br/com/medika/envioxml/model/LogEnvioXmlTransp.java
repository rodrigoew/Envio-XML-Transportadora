package br.com.medika.envioxml.model;

import java.util.Date;

public class LogEnvioXmlTransp {

    private Integer id;
    private Integer nuNota;
    private Integer codParcTransp;
    private String emailDestino;
    private String chaveNfe;
    private Date dhEnvio;
    private String statusEnvio;
    private String mensagem;
    private Date dhCad;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getNuNota() {
        return nuNota;
    }

    public void setNuNota(Integer nuNota) {
        this.nuNota = nuNota;
    }

    public Integer getCodParcTransp() {
        return codParcTransp;
    }

    public void setCodParcTransp(Integer codParcTransp) {
        this.codParcTransp = codParcTransp;
    }

    public String getEmailDestino() {
        return emailDestino;
    }

    public void setEmailDestino(String emailDestino) {
        this.emailDestino = emailDestino;
    }

    public String getChaveNfe() {
        return chaveNfe;
    }

    public void setChaveNfe(String chaveNfe) {
        this.chaveNfe = chaveNfe;
    }

    public Date getDhEnvio() {
        return dhEnvio;
    }

    public void setDhEnvio(Date dhEnvio) {
        this.dhEnvio = dhEnvio;
    }

    public String getStatusEnvio() {
        return statusEnvio;
    }

    public void setStatusEnvio(String statusEnvio) {
        this.statusEnvio = statusEnvio;
    }

    public String getMensagem() {
        return mensagem;
    }

    public void setMensagem(String mensagem) {
        this.mensagem = mensagem;
    }

    public Date getDhCad() {
        return dhCad;
    }

    public void setDhCad(Date dhCad) {
        this.dhCad = dhCad;
    }
}