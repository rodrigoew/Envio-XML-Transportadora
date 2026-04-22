package br.com.medika.envioxml.repository;

import java.sql.Timestamp;

import br.com.medika.envioxml.model.LogEnvioXmlTransp;
import br.com.sankhya.jape.EntityFacade;
import br.com.sankhya.jape.core.JapeSession;
import br.com.sankhya.jape.core.JapeSession.SessionHandle;
import br.com.sankhya.jape.dao.JdbcWrapper;
import br.com.sankhya.jape.sql.NativeSql;
import br.com.sankhya.modelcore.util.EntityFacadeFactory;

public class LogEnvioXmlRepository {

    public static void inserirLog(LogEnvioXmlTransp log) throws Exception {

        SessionHandle hnd = null;
        JdbcWrapper jdbc = null;

        try {
            hnd = JapeSession.open();
            EntityFacade dwfFacade = EntityFacadeFactory.getDWFFacade();

            jdbc = dwfFacade.getJdbcWrapper();
            jdbc.openSession();

            NativeSql sql = new NativeSql(jdbc);

            sql.setNamedParameter("NUNOTA", log.getNuNota());
            sql.setNamedParameter("CODPARCTRANSP", log.getCodParcTransp());
            sql.setNamedParameter("EMAILDESTINO", log.getEmailDestino());
            sql.setNamedParameter("CHAVENFE", log.getChaveNfe());
            sql.setNamedParameter("DHENVIO", log.getDhEnvio() != null ? new Timestamp(log.getDhEnvio().getTime()) : null);
            sql.setNamedParameter("STATUSENVIO", log.getStatusEnvio());
            sql.setNamedParameter("MENSAGEM", log.getMensagem());

            sql.appendSql(
                    " INSERT INTO AD_LOGENVIOXMLTRANSP "
                    + " (NUNOTA, CODPARCTRANSP, EMAILDESTINO, CHAVENFE, DHENVIO, STATUSENVIO, MENSAGEM, DHCAD) "
                    + " VALUES "
                    + " (:NUNOTA, :CODPARCTRANSP, :EMAILDESTINO, :CHAVENFE, :DHENVIO, :STATUSENVIO, :MENSAGEM, GETDATE()) ");

            sql.executeUpdate();

        } finally {
            JdbcWrapper.closeSession(jdbc);
            JapeSession.close(hnd);
        }
    }

    public static boolean jaEnviadoComSucesso(Integer nuNota) throws Exception {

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
                    " SELECT 1 "
                    + " FROM AD_LOGENVIOXMLTRANSP "
                    + " WHERE NUNOTA = :NUNOTA "
                    + "   AND STATUSENVIO = 'SUCESSO' ");

            return sql.executeQuery().next();

        } finally {
            JdbcWrapper.closeSession(jdbc);
            JapeSession.close(hnd);
        }
    }
}