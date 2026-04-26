package com.example.lab

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.lab.databinding.ItemDailyForecastBinding

class DailyForecastAdapter : RecyclerView.Adapter<DailyForecastAdapter.DailyForecastViewHolder>() {

    private val items = mutableListOf<DailyForecast>()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DailyForecastViewHolder {
        val binding = ItemDailyForecastBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return DailyForecastViewHolder(binding)
    }

    override fun onBindViewHolder(holder: DailyForecastViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    fun submitItems(newItems: List<DailyForecast>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }

    class DailyForecastViewHolder(
        private val binding: ItemDailyForecastBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: DailyForecast) {
            val context = binding.root.context
            binding.dayText.text = context.formatDayLabel(item.date)
            binding.conditionText.text = context.getString(weatherDescriptionResId(item.weatherCode))
            binding.conditionText.setCompoundDrawablesRelativeWithIntrinsicBounds(
                weatherIconResId(item.weatherCode),
                0,
                0,
                0
            )
            binding.temperatureText.text = context.getString(
                R.string.daily_temperature_range,
                context.formatTemperature(item.maxTemperature, includeSign = true),
                context.formatTemperature(item.minTemperature, includeSign = true)
            )
            binding.windText.text = context.getString(
                R.string.daily_wind_format,
                context.formatWind(item.maxWindSpeed)
            )
            binding.precipitationText.text = context.getString(
                R.string.daily_precipitation_format,
                context.formatPrecipitation(item.precipitationProbabilityMax)
            )
        }
    }
}
