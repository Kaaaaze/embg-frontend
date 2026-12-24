package embg.repository;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import embg.interfaces.SiswaAlergiRepositoryInterface;
import embg.model.SiswaAlergi;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.Map;

public class ApiSiswaAlergiRepository implements SiswaAlergiRepositoryInterface {

    private static final String BASE_URL = "http://localhost:8080/api/siswa-alergi";

    private final HttpClient client = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(3))
            .build();
    private final ObjectMapper mapper = new ObjectMapper();

    @Override
    public void tambahSiswa(SiswaAlergi siswa) {
        try {
            String json = mapper.writeValueAsString(Map.of(
                    "sekolahId", siswa.getSekolahId(),
                    "namaSiswa", siswa.getNamaSiswa(),
                    "jenisAlergi", siswa.getJenisAlergi()));
            kirim(request(BASE_URL)
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(json))
                    .build());
        } catch (IOException e) {
            throw new RuntimeException("Gagal menyusun data kiriman", e);
        }
    }

    @Override
    public List<SiswaAlergi> ambilBySekolah(int sekolahId) {
        String body = kirim(request(BASE_URL + "?sekolahId=" + sekolahId).GET().build());
        try {
            return mapper.readValue(body, new TypeReference<List<SiswaAlergi>>() { });
        } catch (IOException e) {
            throw new RuntimeException("Respons server tidak bisa dibaca", e);
        }
    }

    @Override
    public void hapusSiswa(int id) {
        kirim(request(BASE_URL + "/" + id).DELETE().build());
    }

    private HttpRequest.Builder request(String url) {
        return HttpRequest.newBuilder(URI.create(url)).timeout(Duration.ofSeconds(5));
    }

    private String kirim(HttpRequest request) {
        try {
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() >= 300) {
                throw new RuntimeException("Server menolak permintaan (HTTP " + response.statusCode() + ")");
            }
            return response.body();
        } catch (IOException e) {
            throw new RuntimeException("Tidak bisa terhubung ke server. Pastikan backend sudah jalan.");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Permintaan dibatalkan");
        }
    }
}