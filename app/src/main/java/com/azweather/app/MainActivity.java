package com.azweather.app;

import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Filter;
import android.widget.ImageView;
import android.widget.TextView;
import android.view.inputmethod.InputMethodManager;
import android.widget.Toast;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.azweather.app.adapter.ForecastAdapter;
import com.azweather.app.api.RetrofitClient;
import com.azweather.app.api.WeatherApi;
import com.azweather.app.model.ForecastResponse;
import com.azweather.app.model.WeatherResponse;
import com.bumptech.glide.Glide;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {

    // ⚠️ کلید API خود را از openweathermap.org دریافت و جایگزین کنید
    private static final String API_KEY = "73a9bbe2eef7a840aea022d57e16d46a";

    private static final String[][] CITIES = {
            {"تهران", "Tehran"},
            {"اصفهان", "Isfahan"},
            {"شیراز", "Shiraz"},
            {"تبریز", "Tabriz"},
            {"مشهد", "Mashhad"},
            {"اهواز", "Ahvaz"},
            {"کرمان", "Kerman"},
            {"یزد", "Yazd"},
            {"رشت", "Rasht"},
            {"کرمانشاه", "Kermanshah"},
            {"ارومیه", "Urmia"},
            {"همدان", "Hamedan"},
            {"زاهدان", "Zahedan"},
            {"بندرعباس", "Bandar Abbas"},
            {"قم", "Qom"},
            {"گرگان", "Gorgan"},
            {"بوشهر", "Bushehr"},
            {"اردبیل", "Ardabil"},
            {"سنندج", "Sanandaj"},
            {"بیرجند", "Birjand"},
            {"ساری", "Sari"},
            {"کرج", "Karaj"},
            {"زنجان", "Zanjan"},
            {"قزوین", "Qazvin"},
            {"خرم‌آباد", "Khorramabad"},
            {"ایلام", "Ilam"},
            {"شهرکرد", "Shahrekord"},
            {"یاسوج", "Yasuj"},
            {"بجنورد", "Bojnord"},
            {"گنبد کاووس", "Gonbad-e Kavus"},
            {"نیشابور", "Neyshabur"},
            {"بم", "Bam"},
            {"جیرفت", "Jiroft"},
            {"لار", "Lar"},
            {"مراغه", "Maragheh"},
            {"میاندوآب", "Miandoab"},
            {"بوکان", "Bukan"},
            {"سقز", "Saqqez"},
            {"مریوان", "Marivan"},
            {"آبادان", "Abadan"},
            {"خرمشهر", "Khorramshahr"},
            {"دزفول", "Dezful"},
            {"ماهشهر", "Mahshahr"}
    };

    private AutoCompleteTextView actvCitySearch;
    private TextView tvCityName, tvDate, tvTemperature, tvDescription, tvFeelsLike;
    private TextView tvHumidity, tvWind, tvPressure, tvVisibility;
    private ImageView ivWeatherIcon;
    private RecyclerView rvForecast;
    private SwipeRefreshLayout swipeRefresh;
    private View mainLayout;
    private View loadingOverlay;

    private WeatherApi weatherApi;
    private ForecastAdapter forecastAdapter;
    private String currentCity = "Tehran";
    private final List<Call<?>> activeCalls = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        weatherApi = RetrofitClient.getInstance().getWeatherApi();

        initViews();
        setupCitySearch();
        setupForecastRecyclerView();

        swipeRefresh.setOnRefreshListener(() -> loadWeather(currentCity));

        loadWeather(currentCity);
    }

    private void initViews() {
        actvCitySearch = findViewById(R.id.actv_city_search);
        tvCityName = findViewById(R.id.tv_city_name);
        tvDate = findViewById(R.id.tv_date);
        tvTemperature = findViewById(R.id.tv_temperature);
        tvDescription = findViewById(R.id.tv_description);
        tvFeelsLike = findViewById(R.id.tv_feels_like);
        tvHumidity = findViewById(R.id.tv_humidity_value);
        tvWind = findViewById(R.id.tv_wind_value);
        tvPressure = findViewById(R.id.tv_pressure_value);
        tvVisibility = findViewById(R.id.tv_visibility_value);
        ivWeatherIcon = findViewById(R.id.iv_weather_icon);
        rvForecast = findViewById(R.id.rv_forecast);
        swipeRefresh = findViewById(R.id.swipe_refresh);
        mainLayout = findViewById(R.id.main_layout);
        loadingOverlay = findViewById(R.id.loading_overlay);
    }

    private void setupCitySearch() {
        CityAdapter adapter = new CityAdapter(this, CITIES);
        actvCitySearch.setAdapter(adapter);
        actvCitySearch.setThreshold(1);

        actvCitySearch.setOnItemClickListener((parent, view, position, id) -> {
            String[] selectedCity = (String[]) parent.getItemAtPosition(position);
            currentCity = selectedCity[1];
            actvCitySearch.setText(selectedCity[0]);
            actvCitySearch.dismissDropDown();
            // Hide keyboard
            actvCitySearch.clearFocus();
            InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
            if (imm != null) imm.hideSoftInputFromWindow(actvCitySearch.getWindowToken(), 0);
            loadWeather(currentCity);
        });

        // Pre-fill with Tehran
        actvCitySearch.setText(CITIES[0][0], false);
    }

    private void setupForecastRecyclerView() {
        forecastAdapter = new ForecastAdapter();
        rvForecast.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        rvForecast.setAdapter(forecastAdapter);
    }

    private <T> void trackCall(Call<T> call) {
        activeCalls.add(call);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        for (Call<?> call : activeCalls) {
            call.cancel();
        }
        activeCalls.clear();
    }

    private void loadWeather(String city) {
        showLoading(true);

        Call<WeatherResponse> weatherCall = weatherApi.getCurrentWeather(city, API_KEY, "metric", "fa");
        trackCall(weatherCall);
        weatherCall.enqueue(new Callback<WeatherResponse>() {
                    @Override
                    public void onResponse(Call<WeatherResponse> call, Response<WeatherResponse> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            updateCurrentWeather(response.body());
                            loadForecast(city);
                        } else {
                            showLoading(false);
                            swipeRefresh.setRefreshing(false);
                            Toast.makeText(MainActivity.this,
                                    getString(R.string.error), Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<WeatherResponse> call, Throwable t) {
                        showLoading(false);
                        swipeRefresh.setRefreshing(false);
                        Toast.makeText(MainActivity.this,
                                getString(R.string.error_network), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void loadForecast(String city) {
        Call<ForecastResponse> forecastCall = weatherApi.getForecast(city, API_KEY, "metric", "fa");
        trackCall(forecastCall);
        forecastCall.enqueue(new Callback<ForecastResponse>() {
                    @Override
                    public void onResponse(Call<ForecastResponse> call, Response<ForecastResponse> response) {
                        showLoading(false);
                        swipeRefresh.setRefreshing(false);
                        if (response.isSuccessful() && response.body() != null) {
                            forecastAdapter.setItems(response.body().list);
                        }
                    }

                    @Override
                    public void onFailure(Call<ForecastResponse> call, Throwable t) {
                        showLoading(false);
                        swipeRefresh.setRefreshing(false);
                    }
                });
    }

    private void updateCurrentWeather(WeatherResponse data) {
        tvCityName.setText(data.name);
        tvDate.setText(getCurrentDateInFarsi());
        tvTemperature.setText(String.format(Locale.getDefault(), "%d°", (int) Math.round(data.main.temp)));
        tvDescription.setText(data.weather.get(0).description);
        tvFeelsLike.setText(String.format(Locale.getDefault(),
                "%s %d°", getString(R.string.feels_like), (int) Math.round(data.main.feelsLike)));

        tvHumidity.setText(String.format(Locale.getDefault(), "%d%%", data.main.humidity));
        tvWind.setText(String.format(Locale.getDefault(), "%.1f %s", data.wind.speed, getString(R.string.meter_per_second)));
        tvPressure.setText(String.format(Locale.getDefault(), "%d %s", data.main.pressure, getString(R.string.hpa)));
        tvVisibility.setText(String.format(Locale.getDefault(), "%.1f %s", data.visibility / 1000.0, getString(R.string.km)));

        String iconUrl = "https://openweathermap.org/img/wn/" + data.weather.get(0).icon + "@4x.png";
        Glide.with(this).load(iconUrl).into(ivWeatherIcon);

        updateBackground(data.weather.get(0).icon, data.weather.get(0).mainCondition);
    }

    private void updateBackground(String iconCode, String condition) {
        int gradientStart, gradientEnd;

        boolean isNight = iconCode.endsWith("n");

        if (isNight) {
            gradientStart = ContextCompat.getColor(this, R.color.night_start);
            gradientEnd = ContextCompat.getColor(this, R.color.night_end);
        } else {
            switch (condition != null ? condition : "") {
                case "Clear":
                    gradientStart = ContextCompat.getColor(this, R.color.sunny_start);
                    gradientEnd = ContextCompat.getColor(this, R.color.sunny_end);
                    break;
                case "Clouds":
                    gradientStart = ContextCompat.getColor(this, R.color.cloudy_start);
                    gradientEnd = ContextCompat.getColor(this, R.color.cloudy_end);
                    break;
                case "Rain":
                case "Drizzle":
                    gradientStart = ContextCompat.getColor(this, R.color.rainy_start);
                    gradientEnd = ContextCompat.getColor(this, R.color.rainy_end);
                    break;
                case "Snow":
                    gradientStart = ContextCompat.getColor(this, R.color.snow_start);
                    gradientEnd = ContextCompat.getColor(this, R.color.snow_end);
                    break;
                case "Thunderstorm":
                    gradientStart = ContextCompat.getColor(this, R.color.storm_start);
                    gradientEnd = ContextCompat.getColor(this, R.color.storm_end);
                    break;
                default:
                    gradientStart = ContextCompat.getColor(this, R.color.default_start);
                    gradientEnd = ContextCompat.getColor(this, R.color.default_end);
                    break;
            }
        }

        GradientDrawable gradient = new GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{gradientStart, gradientEnd});
        mainLayout.setBackground(gradient);
    }

    private void showLoading(boolean show) {
        loadingOverlay.setVisibility(show ? View.VISIBLE : View.GONE);
    }

    private String getCurrentDateInFarsi() {
        SimpleDateFormat sdf = new SimpleDateFormat("EEEE، d MMMM yyyy", new Locale("fa"));
        return sdf.format(new Date());
    }

    /**
     * Custom ArrayAdapter for city search that filters by both Farsi and English names.
     */
    static class CityAdapter extends ArrayAdapter<String[]> {

        private final String[][] allCities;
        private List<String[]> filteredCities;

        CityAdapter(Context context, String[][] cities) {
            super(context, R.layout.item_city_dropdown);
            this.allCities = cities;
            this.filteredCities = new ArrayList<>();
        }

        @Override
        public int getCount() {
            return filteredCities.size();
        }

        @Override
        public String[] getItem(int position) {
            return filteredCities.get(position);
        }

        @Override
        public long getItemId(int position) {
            return position;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            if (convertView == null) {
                convertView = LayoutInflater.from(getContext())
                        .inflate(R.layout.item_city_dropdown, parent, false);
            }

            String[] city = getItem(position);
            TextView tvFarsi = convertView.findViewById(R.id.tv_city_farsi);
            TextView tvEnglish = convertView.findViewById(R.id.tv_city_english);

            if (city != null) {
                tvFarsi.setText(city[0]);
                tvEnglish.setText(city[1]);
            }

            return convertView;
        }

        @Override
        public Filter getFilter() {
            return new Filter() {
                @Override
                protected FilterResults performFiltering(CharSequence constraint) {
                    FilterResults results = new FilterResults();
                    List<String[]> filtered = new ArrayList<>();

                    if (constraint == null || constraint.length() == 0) {
                        // Show all cities when empty
                        for (String[] city : allCities) {
                            filtered.add(city);
                        }
                    } else {
                        String query = constraint.toString().toLowerCase(Locale.getDefault()).trim();
                        for (String[] city : allCities) {
                            if (city[0].toLowerCase(Locale.getDefault()).contains(query)
                                    || city[1].toLowerCase(Locale.getDefault()).contains(query)) {
                                filtered.add(city);
                            }
                        }
                    }

                    results.values = filtered;
                    results.count = filtered.size();
                    return results;
                }

                @Override
                @SuppressWarnings("unchecked")
                protected void publishResults(CharSequence constraint, FilterResults results) {
                    filteredCities.clear();
                    if (results.values != null) {
                        filteredCities.addAll((List<String[]>) results.values);
                    }
                    notifyDataSetChanged();
                }

                @Override
                public CharSequence convertResultToString(Object resultValue) {
                    if (resultValue instanceof String[]) {
                        return ((String[]) resultValue)[0];
                    }
                    return super.convertResultToString(resultValue);
                }
            };
        }
    }
}
