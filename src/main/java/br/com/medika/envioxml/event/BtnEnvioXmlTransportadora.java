package br.com.medika.envioxml.event;

import java.math.BigDecimal;

import br.com.medika.envioxml.model.NotaXmlInfo;
import br.com.medika.envioxml.service.NotaXmlService;
import br.com.sankhya.extensions.actionbutton.AcaoRotinaJava;
import br.com.sankhya.extensions.actionbutton.ContextoAcao;
import br.com.sankhya.extensions.actionbutton.Registro;

public class BtnEnvioXmlTransportadora implements AcaoRotinaJava {

    @Override
    public void doAction(ContextoAcao contexto) throws Exception {

        Registro[] linhas = contexto.getLinhas();

        if (linhas == null || linhas.length != 1) {
            contexto.mostraErro("Selecione exatamente uma nota.");
            return;
        }

        Integer nuNota = ((BigDecimal) linhas[0].getCampo("NUNOTA")).intValue();

        NotaXmlInfo info = NotaXmlService.buscarDadosNota(nuNota);

        if (info == null) {
            contexto.mostraErro("Nenhuma informação da nota foi encontrada.");
            return;
        }

        System.out.println("INFO NOTA: " + info);

        contexto.setMensagemRetorno("Consulta executada com sucesso. Transportadora: " + info.getNomeTransportadora());
    }
}