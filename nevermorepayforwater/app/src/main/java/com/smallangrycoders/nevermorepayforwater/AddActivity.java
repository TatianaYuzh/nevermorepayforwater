package com.smallangrycoders.nevermorepayforwater;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.webkit.JavascriptInterface;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.io.IOException;
import java.net.URLEncoder;
import java.time.LocalDateTime;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
public class AddActivity extends Activity {
    private Button btSave,btCancel,btFindCoor;
    private EditText etLoc,etLat,etLon;
    private WebView webMap;
    private android.widget.TextView tvTemperature;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.add_activity);
        btSave = (Button) findViewById(R.id.butSave);
        btCancel = (Button) findViewById(R.id.butCancel);
        btFindCoor = (Button) findViewById(R.id.butFindCoor);
        etLoc = (EditText) findViewById(R.id.City);
        etLat = (EditText) findViewById(R.id.etLat);
        etLon = (EditText) findViewById(R.id.etLon);
        tvTemperature = (android.widget.TextView) findViewById(R.id.tvTemperature);
        
        // Initialize WebView for map picker
        webMap = (WebView) findViewById(R.id.webMap);
        if (webMap != null) {
            webMap.getSettings().setJavaScriptEnabled(true);
            webMap.setWebViewClient(new WebViewClient());
            webMap.addJavascriptInterface(new MapPickerJSInterface(), "Android");
            webMap.loadUrl("file:///android_asset/map_picker.html");
        }

        btSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                StCity stcity=new StCity(-1,etLoc.getText().toString(),"0", etLat.getText().toString(), etLon.getText().toString(), 1, LocalDateTime.now());
                Intent intent=getIntent();
                intent.putExtra("StCity", stcity);
                setResult(RESULT_OK,intent);
                finish();
            }
        });

        btCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
        btFindCoor.setOnClickListener(view -> findAndDisplayCoordinates());
    }

    private void findAndDisplayCoordinates() {
        String cityName = etLoc.getText().toString().trim();
        if (cityName.isEmpty()) {
            showToast("Введите название города");
            return;
        }
        makeGeocodingRequest(cityName);
    }

    private void makeGeocodingRequest(String cityName) {
        OkHttpClient client = new OkHttpClient();
        String url = "https://nominatim.openstreetmap.org/search?q=" +
                URLEncoder.encode(cityName) +
                "&format=json&limit=1&accept-language=ru";

        Request request = new Request.Builder()
                .url(url)
                .header("User-Agent", "nevermorepayforwater")
                .header("Accept-Language", "ru")
                .build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                handleGeocodingResult(null, "Ошибка соединения");
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if (!response.isSuccessful()) {
                    handleGeocodingResult(null, "Ошибка сервера");
                    return;
                }

                if (response.body() == null) {
                    handleGeocodingResult(null, "Ошибка сервера");
                    return;
                }

                processGeocodingResponse(response.body().string());
            }
        });
    }

    private void processGeocodingResponse(String jsonData) {
        try {
            JSONArray jsonArray = new JSONArray(jsonData);
            if (jsonArray.length() > 0) {
                JSONObject firstResult = jsonArray.getJSONObject(0);
                handleGeocodingResult(firstResult, null);
            } else {
                handleGeocodingResult(null, "Город не найден");
            }
        } catch (JSONException e) {
            handleGeocodingResult(null, "Ошибка обработки данных");
        }
    }

    private void handleGeocodingResult(JSONObject result, String error) {
        runOnUiThread(() -> {
            if (error != null) {
                Toast.makeText(AddActivity.this, error, Toast.LENGTH_SHORT).show();
                return;
            }

            try {
                etLat.setText(result.getString("lat"));
                etLon.setText(result.getString("lon"));
            } catch (JSONException e) {
                Toast.makeText(AddActivity.this, "Ошибка формата данных", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showToast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    /**
     * JavaScript interface for map picker
     * Handles coordinate selection from map
     */
    private class MapPickerJSInterface {
        @JavascriptInterface
        public void pick(double lat, double lng) {
            runOnUiThread(() -> {
                etLat.setText(String.valueOf(lat));
                etLon.setText(String.valueOf(lng));
                // Automatically reverse geocode to get city name
                reverseGeocodeAndFetchWeather(lat, lng);
            });
        }
    }

    /**
     * Reverse geocode coordinates to get city name
     */
    private void reverseGeocodeAndFetchWeather(double lat, double lng) {
        OkHttpClient client = new OkHttpClient();
        String url = "https://nominatim.openstreetmap.org/reverse?format=json&lat=" + lat + "&lon=" + lng;

        Request request = new Request.Builder()
                .url(url)
                .header("User-Agent", "nevermorepayforwater")
                .header("accept-language", "ru")
                .build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                // If reverse geocode fails, just keep coordinates
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if (!response.isSuccessful() || response.body() == null) {
                    return;
                }
                try {
                    JSONObject result = new JSONObject(response.body().string());
                    String address = result.optString("address", "");
                    if (!address.isEmpty()) {
                        // Try to extract city name from address
                        JSONObject addressObj = result.optJSONObject("address");
                        if (addressObj != null) {
                            String city = addressObj.optString("city", 
                                addressObj.optString("town", 
                                addressObj.optString("village", "")));
                            if (!city.isEmpty()) {
                                runOnUiThread(() -> etLoc.setText(city));
                            }
                        }
                    }
                } catch (JSONException e) {
                    // Ignore parse errors
                }
            }
        });
        
        // Fetch current weather
        fetchWeather(lat, lng);
    }
    
    /**
     * Fetch current weather for the given coordinates using Open-Meteo API
     */
    private void fetchWeather(double lat, double lng) {
        OkHttpClient client = new OkHttpClient();
        String url = "https://api.open-meteo.com/v1/forecast?latitude=" + lat + 
                "&longitude=" + lng + 
                "&current=temperature_2m,weather_code&temperature_unit=celsius";

        Request request = new Request.Builder()
                .url(url)
                .build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                // If weather fetch fails, just show dash
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if (!response.isSuccessful() || response.body() == null) {
                    return;
                }
                try {
                    JSONObject result = new JSONObject(response.body().string());
                    JSONObject current = result.optJSONObject("current");
                    if (current != null) {
                        double temp = current.optDouble("temperature_2m", Double.NaN);
                        if (!Double.isNaN(temp)) {
                            String tempStr = String.format("%.1f°C", temp);
                            runOnUiThread(() -> tvTemperature.setText("🌡️ Температура: " + tempStr));
                        }
                    }
                } catch (JSONException e) {
                    // Ignore parse errors
                }
            }
        });
    }
}
