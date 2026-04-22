package br.com.medika.envioxml.service;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

import org.json.JSONObject;

public class EmailService {

    // =========================
    // CONFIGURAÇÕES MICROSOFT
    // =========================

    // TODO: externalizar depois para parâmetro/tabela
	private static final String CLIENT_ID = "";
    private static final String CLIENT_SECRET = "";
    private static final String TENANT_ID = ""; //id da Microsoft

    // Conta remetente que enviará o e-mail pelo Graph
    private static final String EMAIL_REMETENTE = "";

    private static final String TOKEN_URL =
            "https://login.microsoftonline.com/" + TENANT_ID + "/oauth2/v2.0/token";

    private static final String GRAPH_SENDMAIL_URL =
            "https://graph.microsoft.com/v1.0/users/" + EMAIL_REMETENTE + "/sendMail";

    // Cache simples do token
    private static String cachedToken;
    private static long tokenExpiryTimeMillis;

    public static void enviarXmlParaTransportadora(String emailDestino, String numNota, String chaveNfe, String xml)
            throws Exception {

        if (emailDestino == null || emailDestino.trim().isEmpty()) {
            throw new Exception("E-mail de destino não informado.");
        }

        if (xml == null || xml.trim().isEmpty()) {
            throw new Exception("XML não informado para envio.");
        }

        String accessToken = getAccessToken();

        String assunto = "XML NF-e - Nota " + numNota + " - Chave " + chaveNfe;
        String corpo = "Prezados,\n\n"
                + "Segue em anexo o XML da NF-e.\n\n"
                + "Nota: " + numNota + "\n"
                + "Chave NF-e: " + chaveNfe + "\n\n"
                + "Atenciosamente.";

        String xmlBase64 = Base64.getEncoder().encodeToString(xml.getBytes(StandardCharsets.UTF_8));

        String payload = montarPayload(emailDestino, assunto, corpo, numNota, xmlBase64);

        enviarRequisicaoGraph(accessToken, payload);
    }

    private static synchronized String getAccessToken() throws Exception {

        long agora = System.currentTimeMillis();

        if (cachedToken != null && agora < tokenExpiryTimeMillis) {
            return cachedToken;
        }

        String form = "client_id=" + URLEncoder.encode(CLIENT_ID, "UTF-8")
                + "&scope=" + URLEncoder.encode("https://graph.microsoft.com/.default", "UTF-8")
                + "&client_secret=" + URLEncoder.encode(CLIENT_SECRET, "UTF-8")
                + "&grant_type=" + URLEncoder.encode("client_credentials", "UTF-8");

        URL url = new URL(TOKEN_URL);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();

        conn.setRequestMethod("POST");
        conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");
        conn.setDoOutput(true);

        try (OutputStream os = conn.getOutputStream()) {
            os.write(form.getBytes(StandardCharsets.UTF_8));
        }

        int responseCode = conn.getResponseCode();

        StringBuilder response = new StringBuilder();
        try (BufferedReader br = new BufferedReader(new InputStreamReader(
                responseCode >= 200 && responseCode < 300 ? conn.getInputStream() : conn.getErrorStream(),
                StandardCharsets.UTF_8))) {

            String line;
            while ((line = br.readLine()) != null) {
                response.append(line);
            }
        }

        if (responseCode < 200 || responseCode >= 300) {
            throw new Exception("Erro ao obter token Microsoft Graph. HTTP " + responseCode + " - " + response);
        }

        JSONObject json = new JSONObject(response.toString());

        String accessToken = json.getString("access_token");
        int expiresIn = json.optInt("expires_in", 3600);

        cachedToken = accessToken;
        tokenExpiryTimeMillis = System.currentTimeMillis() + ((expiresIn - 60) * 1000L);

        return accessToken;
    }

    private static String montarPayload(String emailDestino, String assunto, String corpo, String numNota,
            String xmlBase64) {

        String nomeArquivo = "NFe_" + numNota + ".xml";

        return "{"
                + "\"message\":{"
                + "\"subject\":\"" + escapeJson(assunto) + "\","
                + "\"body\":{"
                + "\"contentType\":\"Text\","
                + "\"content\":\"" + escapeJson(corpo) + "\""
                + "},"
                + "\"toRecipients\":[{"
                + "\"emailAddress\":{"
                + "\"address\":\"" + escapeJson(emailDestino) + "\""
                + "}"
                + "}],"
                + "\"attachments\":[{"
                + "\"@odata.type\":\"#microsoft.graph.fileAttachment\","
                + "\"name\":\"" + escapeJson(nomeArquivo) + "\","
                + "\"contentType\":\"application/xml\","
                + "\"contentBytes\":\"" + xmlBase64 + "\""
                + "}]"
                + "},"
                + "\"saveToSentItems\":true"
                + "}";
    }

    private static void enviarRequisicaoGraph(String accessToken, String payload) throws Exception {

        URL url = new URL(GRAPH_SENDMAIL_URL);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();

        conn.setRequestMethod("POST");
        conn.setRequestProperty("Authorization", "Bearer " + accessToken);
        conn.setRequestProperty("Content-Type", "application/json");
        conn.setDoOutput(true);

        try (OutputStream os = conn.getOutputStream()) {
            os.write(payload.getBytes(StandardCharsets.UTF_8));
        }

        int responseCode = conn.getResponseCode();

        StringBuilder response = new StringBuilder();
        try (BufferedReader br = new BufferedReader(new InputStreamReader(
                responseCode >= 200 && responseCode < 300 ? conn.getInputStream() : conn.getErrorStream(),
                StandardCharsets.UTF_8))) {

            String line;
            while ((line = br.readLine()) != null) {
                response.append(line);
            }
        }

        // O Graph geralmente retorna 202 Accepted no sendMail
        if (responseCode != 202 && responseCode != 200) {
            throw new Exception("Erro ao enviar e-mail pelo Microsoft Graph. HTTP " + responseCode + " - " + response);
        }
    }

    private static String escapeJson(String value) {
        if (value == null) {
            return "";
        }

        return value
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\r", "\\r")
                .replace("\n", "\\n")
                .replace("\t", "\\t");
    }
}