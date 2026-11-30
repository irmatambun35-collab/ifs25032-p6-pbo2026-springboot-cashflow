package org.delcom.ifs25032springbootcashflow.adapter.ai;

import org.delcom.ifs25032springbootcashflow.domain.entity.AiGeneratedTransaction;
import org.delcom.ifs25032springbootcashflow.domain.entity.TransactionType;
import org.delcom.ifs25032springbootcashflow.domain.exception.DomainException;
import org.delcom.ifs25032springbootcashflow.domain.exception.ValidationException;
import org.delcom.ifs25032springbootcashflow.domain.repository.IFinanceAiService;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/** Adapter HTTP ke API OpenAI-compatible (/chat/completions). */
public class OpenAiFinanceService implements IFinanceAiService {
    private static final String SYSTEM = "Anda asisten pencatat keuangan. Ubah teks pengguna menjadi daftar transaksi. "
            + "Balas HANYA dengan JSON array tanpa markdown, bentuk: "
            + "[{\"description\":\"teks\",\"amount\":12345,\"type\":\"INCOME\"|\"EXPENSE\"}]. "
            + "amount adalah bilangan bulat rupiah positif.";

    private final String endpoint;
    private final String key;
    private final String model;
    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();

    public OpenAiFinanceService(String endpoint, String key, String model) {
        this.endpoint = endpoint == null ? "" : endpoint.replaceAll("/+$", "");
        this.key = key;
        this.model = model;
    }

    @Override
    public List<AiGeneratedTransaction> generateTransactions(String prompt) throws DomainException {
        if (endpoint.isBlank() || key == null || key.isBlank() || model == null || model.isBlank())
            throw new ValidationException("OPENAI_ENDPOINT / OPENAI_KEY / OPENAI_MODEL belum diisi");
        JSONObject body = new JSONObject().put("model", model).put("temperature", 0.2).put("messages",
                new JSONArray().put(new JSONObject().put("role", "system").put("content", SYSTEM))
                        .put(new JSONObject().put("role", "user").put("content", prompt)));
        HttpRequest req = HttpRequest.newBuilder(URI.create(endpoint + "/chat/completions"))
                .timeout(Duration.ofSeconds(60)).header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + key)
                .POST(HttpRequest.BodyPublishers.ofString(body.toString())).build();
        try {
            HttpResponse<String> res = http.send(req, HttpResponse.BodyHandlers.ofString());
            if (res.statusCode() / 100 != 2) throw new DomainException("Layanan AI menolak permintaan (HTTP " + res.statusCode() + ")");
            String content = new JSONObject(res.body()).getJSONArray("choices").getJSONObject(0)
                    .getJSONObject("message").getString("content");
            return parse(content);
        } catch (IOException | JSONException | IllegalArgumentException e) {
            throw new DomainException("Gagal memproses respons AI: " + e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new DomainException("Permintaan AI dibatalkan");
        }
    }

    static List<AiGeneratedTransaction> parse(String content) throws DomainException {
        int s = content.indexOf('['), e = content.lastIndexOf(']');
        if (s < 0 || e < s) throw new DomainException("Respons AI bukan JSON array");
        JSONArray arr = new JSONArray(content.substring(s, e + 1));
        List<AiGeneratedTransaction> out = new ArrayList<>();
        for (int i = 0; i < arr.length(); i++) {
            JSONObject o = arr.getJSONObject(i);
            long amount = Math.round(o.getDouble("amount"));
            String type = o.getString("type").trim().toUpperCase();
            TransactionType t = type.startsWith("INC") || type.startsWith("PEMASUKAN")
                    ? TransactionType.INCOME : TransactionType.EXPENSE;
            if (amount > 0 && !o.getString("description").isBlank())
                out.add(new AiGeneratedTransaction(o.getString("description").strip(), amount, t));
        }
        return out;
    }
}
