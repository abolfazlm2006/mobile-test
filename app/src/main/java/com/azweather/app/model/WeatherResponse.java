package com.azweather.app.model;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class WeatherResponse {

    @SerializedName("main")
    public Main main;

    @SerializedName("weather")
    public List<Weather> weather;

    @SerializedName("wind")
    public Wind wind;

    @SerializedName("visibility")
    public int visibility;

    @SerializedName("name")
    public String name;

    @SerializedName("cod")
    public int cod;

    public static class Main {
        @SerializedName("temp")
        public double temp;

        @SerializedName("feels_like")
        public double feelsLike;

        @SerializedName("humidity")
        public int humidity;

        @SerializedName("pressure")
        public int pressure;
    }

    public static class Weather {
        @SerializedName("description")
        public String description;

        @SerializedName("icon")
        public String icon;

        @SerializedName("main")
        public String mainCondition;
    }

    public static class Wind {
        @SerializedName("speed")
        public double speed;
    }
}
