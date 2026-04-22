package br.com.medika.envioxml.event;

import java.util.Date;
import java.util.List;

import org.cuckoo.core.ScheduledAction;
import org.cuckoo.core.ScheduledActionContext;

import br.com.medika.envioxml.model.LogEnvioXmlTransp;
import br.com.medika.envioxml.model.NotaXmlInfo;
import br.com.medika.envioxml.repository.LogEnvioXmlRepository;
import br.com.medika.envioxml.service.EmailService;
import br.com.medika.envioxml.service.NotaXmlService;

public class ProcessadorEnvioXmlTransportadora implements ScheduledAction {

    private static final String EMAIL_DESTINO = "brixpoaxml@brixcargo.com.br";

    public static void main(String[] args) throws Exception {
        processar();
    }

    @Override
    public void onTime(ScheduledActionContext contexto) {
        System.out.println("### ACAO AGENDADA ENVIO XML TRANSPORTADORA DISPARADA ###");
        try {
            processar();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void processar() throws Exception {

        System.out.println("### INICIO PROCESSAMENTO XML TRANSPORTADORA ###");

        List<NotaXmlInfo> notas = NotaXmlService.buscarNotasPendentes();

        System.out.println("### TOTAL DE NOTAS PENDENTES: " + (notas != null ? notas.size() : 0) + " ###");

        if (notas == null || notas.isEmpty()) {
            return;
        }

        for (NotaXmlInfo info : notas) {

            System.out.println("PROCESSANDO NUNOTA: " + info.getNuNota());

            try {

                if (LogEnvioXmlRepository.jaEnviadoComSucesso(info.getNuNota())) {
                    System.out.println("JA ENVIADO - IGNORANDO: " + info.getNuNota());
                    continue;
                }

                if (info.getXmlNfe() == null || info.getXmlNfe().trim().isEmpty()) {

                    LogEnvioXmlTransp log = new LogEnvioXmlTransp();
                    log.setNuNota(info.getNuNota());
                    log.setCodParcTransp(info.getCodParcTransp());
                    log.setEmailDestino(EMAIL_DESTINO);
                    log.setChaveNfe(info.getChaveNfe());
                    log.setStatusEnvio("SEM_XML");
                    log.setMensagem("XML não encontrado.");
                    log.setDhEnvio(new Date());

                    LogEnvioXmlRepository.inserirLog(log);
                    continue;
                }

                EmailService.enviarXmlParaTransportadora(
                        EMAIL_DESTINO,
                        info.getNumNota(),
                        info.getChaveNfe(),
                        info.getXmlNfe()
                );

                System.out.println("XML ENVIADO COM SUCESSO PARA NUNOTA: " + info.getNuNota());

                LogEnvioXmlTransp log = new LogEnvioXmlTransp();
                log.setNuNota(info.getNuNota());
                log.setCodParcTransp(info.getCodParcTransp());
                log.setEmailDestino(EMAIL_DESTINO);
                log.setChaveNfe(info.getChaveNfe());
                log.setStatusEnvio("SUCESSO");
                log.setMensagem("XML enviado com sucesso.");
                log.setDhEnvio(new Date());

                LogEnvioXmlRepository.inserirLog(log);

            } catch (Exception e) {

                System.out.println("ERRO AO ENVIAR XML DA NUNOTA: " + info.getNuNota());
                e.printStackTrace();

                LogEnvioXmlTransp log = new LogEnvioXmlTransp();
                log.setNuNota(info.getNuNota());
                log.setCodParcTransp(info.getCodParcTransp());
                log.setEmailDestino(EMAIL_DESTINO);
                log.setChaveNfe(info.getChaveNfe());
                log.setStatusEnvio("ERRO");
                log.setMensagem(e.getMessage() != null ? e.getMessage() : "Erro sem mensagem.");
                log.setDhEnvio(new Date());

                try {
                    LogEnvioXmlRepository.inserirLog(log);
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }
        }
    }
}