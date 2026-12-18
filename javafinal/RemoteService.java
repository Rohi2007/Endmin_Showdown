import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.URI;
import java.time.Duration;
import org.json.JSONObject;

public class RemoteService {

    private static String baseUrl =
            "http://localhost:8000";

    private static final HttpClient client =
            HttpClient.newBuilder()
                    .connectTimeout(Duration.ofSeconds(5))
                    .build();

    public static void setBaseUrl(String url) {

        if (url != null && !url.isBlank()) {
            baseUrl = url;
        }
    }

    private static boolean isDemoMode() {

        return Boolean.getBoolean("endmin.demo");
    }

    public static boolean postResult(
            String username,
            String gameCode,
            boolean win,
            int timeSeconds) {

        // Keep demo data local
        if (isDemoMode()) {
            return false;
        }

        try {

            JSONObject payload = new JSONObject();

            payload.put("username", username);
            payload.put("game", gameCode);
            payload.put("win", win);
            payload.put("time", timeSeconds);

            HttpRequest req = HttpRequest.newBuilder()
                    .uri(URI.create(baseUrl + "/submit"))
                    .timeout(Duration.ofSeconds(5))
                    .header("Content-Type", "application/json")
                    .POST(
                            HttpRequest.BodyPublishers.ofString(
                                    payload.toString()
                            )
                    )
                    .build();

            HttpResponse<String> resp = client.send(
                    req,
                    HttpResponse.BodyHandlers.ofString()
            );

            return resp.statusCode() == 200;

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();
            return false;

        } catch (Exception e) {

            return false;
        }
    }

    public static String fetchGlobalLeaderboard() {

        // Do not contact a remote server in demo mode
        if (isDemoMode()) {
            return "Remote leaderboard is unavailable in demo mode.";
        }

        try {

            HttpRequest req = HttpRequest.newBuilder()
                    .uri(URI.create(baseUrl + "/leaderboard"))
                    .timeout(Duration.ofSeconds(5))
                    .header("Accept", "text/plain")
                    .build();

            HttpResponse<String> resp = client.send(
                    req,
                    HttpResponse.BodyHandlers.ofString()
            );

            if (resp.statusCode() == 200) {
                return resp.body();
            }

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();

        } catch (Exception e) {

            // Remote service is unavailable
        }

        return "(unable to fetch remote leaderboard)";
    }
}