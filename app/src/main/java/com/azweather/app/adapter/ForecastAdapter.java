package com.azweather.app.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.azweather.app.R;
import com.azweather.app.model.ForecastResponse;
import com.bumptech.glide.Glide;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

public class ForecastAdapter extends RecyclerView.Adapter<ForecastAdapter.ViewHolder> {

    private final List<ForecastResponse.ForecastItem> items = new ArrayList<>();

    public void setItems(List<ForecastResponse.ForecastItem> newItems) {
        items.clear();
        // Filter to get one entry per day (noon forecast)
        for (ForecastResponse.ForecastItem item : newItems) {
            if (item.dtTxt.contains("12:00:00")) {
                items.add(item);
            }
        }
        // If we didn't get enough noon entries, take every 8th item (24h apart)
        if (items.size() < 3) {
            items.clear();
            for (int i = 0; i < newItems.size(); i += 8) {
                items.add(newItems.get(i));
            }
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_forecast, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ForecastResponse.ForecastItem item = items.get(position);
        holder.bind(item);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvDay;
        private final TextView tvTempMax;
        private final TextView tvTempMin;
        private final TextView tvDesc;
        private final ImageView ivIcon;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvDay = itemView.findViewById(R.id.tv_forecast_day);
            tvTempMax = itemView.findViewById(R.id.tv_forecast_temp_max);
            tvTempMin = itemView.findViewById(R.id.tv_forecast_temp_min);
            tvDesc = itemView.findViewById(R.id.tv_forecast_desc);
            ivIcon = itemView.findViewById(R.id.iv_forecast_icon);
        }

        void bind(ForecastResponse.ForecastItem item) {
            tvDay.setText(formatDay(item.dt));
            tvTempMax.setText(String.format(Locale.getDefault(), "%d°", (int) Math.round(item.main.tempMax)));
            tvTempMin.setText(String.format(Locale.getDefault(), "%d°", (int) Math.round(item.main.tempMin)));
            tvDesc.setText(item.weather.get(0).description);

            String iconUrl = "https://openweathermap.org/img/wn/" + item.weather.get(0).icon + "@2x.png";
            Glide.with(itemView.getContext()).load(iconUrl).into(ivIcon);
        }

        private String formatDay(long timestamp) {
            SimpleDateFormat sdf = new SimpleDateFormat("EEEE", new Locale("fa"));
            sdf.setTimeZone(TimeZone.getDefault());
            return sdf.format(new Date(timestamp * 1000));
        }
    }
}
