package br.com.medika.envioxml.repository;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

import br.com.medika.envioxml.model.NotaXmlInfo;
import br.com.sankhya.jape.EntityFacade;
import br.com.sankhya.jape.core.JapeSession;
import br.com.sankhya.jape.core.JapeSession.SessionHandle;
import br.com.sankhya.jape.dao.JdbcWrapper;
import br.com.sankhya.jape.sql.NativeSql;
import br.com.sankhya.modelcore.util.EntityFacadeFactory;

public class NotaRepository {

    public static final Integer CODPARCTRANSP_BRIX = 23094;

    public static NotaXmlInfo buscarNotaParaEnvio(Integer nuNota) throws Exception {

        SessionHandle hnd = null;
        JdbcWrapper jdbc = null;

        try {
            hnd = JapeSession.open();
            EntityFacade dwfFacade = EntityFacadeFactory.getDWFFacade();

            jdbc = dwfFacade.getJdbcWrapper();
            jdbc.openSession();

            NativeSql sql = new NativeSql(jdbc);

            sql.setNamedParameter("NUNOTA", nuNota);

            sql.appendSql(
                    " SELECT "
                    + " CAB.NUNOTA, "
                    + " CAB.NUMNOTA, "		
                    + " CAB.CODPARCTRANSP, "
                    + " PAR.NOMEPARC AS NOMETRANSPORTADORA, "
                    + " NFE.CHAVENFE, "
                    + " CAST(NFE.XML AS VARCHAR(MAX)) AS XMLNFE "
                    + " FROM TGFCAB CAB "
                    + " LEFT JOIN TGFPAR PAR ON PAR.CODPARC = CAB.CODPARCTRANSP "
                    + " LEFT JOIN TGFNFE NFE ON NFE.NUNOTA = CAB.NUNOTA "
                    + " WHERE CAB.NUNOTA = :NUNOTA ");

            ResultSet rs = sql.executeQuery();

            if (rs.next()) {
                NotaXmlInfo info = new NotaXmlInfo();

                BigDecimal nuNotaBd = rs.getBigDecimal("NUNOTA");
                BigDecimal codParcTranspBd = rs.getBigDecimal("CODPARCTRANSP");

                info.setNuNota(nuNotaBd != null ? nuNotaBd.intValue() : null);
                info.setCodParcTransp(codParcTranspBd != null ? codParcTranspBd.intValue() : null);
                info.setNomeTransportadora(rs.getString("NOMETRANSPORTADORA"));
                info.setChaveNfe(rs.getString("CHAVENFE"));
                info.setXmlNfe(rs.getString("XMLNFE"));
                info.setNumNota(rs.getString("NUMNOTA"));

                return info;
            }

            return null;

        } finally {
            JdbcWrapper.closeSession(jdbc);
            JapeSession.close(hnd);
        }
    }

    public static List<NotaXmlInfo> buscarNotasPendentesEnvio() throws Exception {

        SessionHandle hnd = null;
        JdbcWrapper jdbc = null;

        try {
            hnd = JapeSession.open();
            EntityFacade dwfFacade = EntityFacadeFactory.getDWFFacade();

            jdbc = dwfFacade.getJdbcWrapper();
            jdbc.openSession();

            NativeSql sql = new NativeSql(jdbc);

            sql.setNamedParameter("CODPARCTRANSP", CODPARCTRANSP_BRIX);

            sql.appendSql(
                    " SELECT "
                    + " CAB.NUNOTA, "
                    + " CAB.NUMNOTA, "
                    + " CAB.CODPARCTRANSP, "
                    + " PAR.NOMEPARC AS NOMETRANSPORTADORA, "
                    + " NFE.CHAVENFE, "
                    + " CAST(NFE.XML AS VARCHAR(MAX)) AS XMLNFE "
                    + " FROM TGFCAB CAB "
                    + " INNER JOIN TGFPAR PAR ON PAR.CODPARC = CAB.CODPARCTRANSP "
                    + " INNER JOIN TGFNFE NFE ON NFE.NUNOTA = CAB.NUNOTA "
                    + " WHERE CAB.CODPARCTRANSP = :CODPARCTRANSP "
                    + "   AND NFE.CHAVENFE IS NOT NULL "
                    + "   AND NFE.XML IS NOT NULL "
                    + "   AND NOT EXISTS ( "
                    + "       SELECT 1 "
                    + "       FROM AD_LOGENVIOXMLTRANSP LOG "
                    + "       WHERE LOG.NUNOTA = CAB.NUNOTA "
                    + "         AND LOG.STATUSENVIO = 'SUCESSO' "
                    + "   ) ");

            ResultSet rs = sql.executeQuery();

            List<NotaXmlInfo> lista = new ArrayList<>();

            while (rs.next()) {
                NotaXmlInfo info = new NotaXmlInfo();

                BigDecimal nuNotaBd = rs.getBigDecimal("NUNOTA");
                BigDecimal codParcTranspBd = rs.getBigDecimal("CODPARCTRANSP");

                info.setNuNota(nuNotaBd != null ? nuNotaBd.intValue() : null);
                info.setCodParcTransp(codParcTranspBd != null ? codParcTranspBd.intValue() : null);
                info.setNomeTransportadora(rs.getString("NOMETRANSPORTADORA"));
                info.setChaveNfe(rs.getString("CHAVENFE"));
                info.setXmlNfe(rs.getString("XMLNFE"));
                info.setNumNota(rs.getString("NUMNOTA"));

                lista.add(info);
            }

            return lista;

        } finally {
            JdbcWrapper.closeSession(jdbc);
            JapeSession.close(hnd);
        }
    }
}