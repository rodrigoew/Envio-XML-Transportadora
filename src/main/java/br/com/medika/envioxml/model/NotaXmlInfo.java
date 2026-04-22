package br.com.medika.envioxml.model;

public class NotaXmlInfo {

    private Integer nuNota;
    private Integer codParcTransp;
    private String nomeTransportadora;
    private String chaveNfe;
    //private String statusNfe;
    private String xmlNfe;
    private String numNota;
    
    public String getNumNota() {
    	return numNota;
    }
    public void setNumNota(String numNota) {
    	this.numNota = numNota;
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

    public String getNomeTransportadora() {
        return nomeTransportadora;
    }

    public void setNomeTransportadora(String nomeTransportadora) {
        this.nomeTransportadora = nomeTransportadora;
    }

    public String getChaveNfe() {
        return chaveNfe;
    }

    public void setChaveNfe(String chaveNfe) {
        this.chaveNfe = chaveNfe;
    }

    public String getXmlNfe() {
        return xmlNfe;
    }

    public void setXmlNfe(String xmlNfe) {
        this.xmlNfe = xmlNfe;
    }

    @Override
    public String toString() {
        return "NotaXmlInfo [nuNota=" + nuNota + ", numNota=" + numNota + ", codParcTransp=" + codParcTransp
                + ", nomeTransportadora=" + nomeTransportadora + ", chaveNfe=" + chaveNfe + "]";
    }
}