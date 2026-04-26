package com.example.lab

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.recyclerview.widget.RecyclerView
import com.example.lab.databinding.ItemCityForecastBinding

class CityForecastAdapter(
    private val onCityClick: (TrackedCity) -> Unit,
    private val onDeleteClick: (TrackedCity) -> Unit
) : RecyclerView.Adapter<CityForecastAdapter.CityForecastViewHolder>() {

    private val items = mutableListOf<CityCardUiState>()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CityForecastViewHolder {
        val binding = ItemCityForecastBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return CityForecastViewHolder(binding, onCityClick, onDeleteClick)
    }

    override fun onBindViewHolder(holder: CityForecastViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    fun submitItems(newItems: List<CityCardUiState>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }

    class CityForecastViewHolder(
        private val binding: ItemCityForecastBinding,
        private val onCityClick: (TrackedCity) -> Unit,
        private val onDeleteClick: (TrackedCity) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: CityCardUiState) {
            val context = binding.root.context
            binding.cityName.text = item.city.displayName
            binding.deleteButton.isVisible = item.city.isUserAdded
            binding.deleteButton.setOnClickListener {
                onDeleteClick(item.city)
            }

            when (val state = item.loadState) {
                CityCardLoadState.Loading -> {
                    binding.cityCard.setOnClickListener(null)
                    binding.cityCard.isClickable = false
                    binding.cityMeta.isVisible = false
                    binding.stateText.isVisible = true
                    binding.stateText.text = context.getString(R.string.state_loading_card)
                    binding.stateText.setBackgroundResource(R.drawable.bg_state_loading)
                    binding.stateText.setTextColor(
                        ContextCompat.getColor(context, R.color.lab_primary_dark)
                    )
                    binding.contentGroup.isVisible = false
                    binding.currentSummary.setCompoundDrawablesRelativeWithIntrinsicBounds(
                        0,
                        0,
                        0,
                        0
                    )
                }

                is CityCardLoadState.Error -> {
                    binding.cityCard.setOnClickListener(null)
                    binding.cityCard.isClickable = false
                    binding.cityMeta.isVisible = false
                    binding.stateText.isVisible = true
                    binding.stateText.text = context.resolveErrorMessage(state.reason)
                    binding.stateText.setBackgroundResource(R.drawable.bg_state_error)
                    binding.stateText.setTextColor(
                        ContextCompat.getColor(context, R.color.lab_error)
                    )
                    binding.contentGroup.isVisible = false
                    binding.currentSummary.setCompoundDrawablesRelativeWithIntrinsicBounds(
                        0,
                        0,
                        0,
                        0
                    )
                }

                is CityCardLoadState.Success -> {
                    val forecast = state.forecast
                    binding.cityCard.isClickable = true
                    binding.cityCard.setOnClickListener {
                        onCityClick(item.city)
                    }

                    binding.cityMeta.isVisible = true
                    binding.cityMeta.text = context.formatForecastMeta(
                        latitude = forecast.latitude,
                        longitude = forecast.longitude,
                        timezone = forecast.timezone,
                        timezoneAbbreviation = forecast.timezoneAbbreviation
                    )

                    binding.stateText.isVisible = false
                    binding.contentGroup.isVisible = true
                    binding.currentTemperature.text = context.formatTemperature(
                        forecast.currentTemperature,
                        includeSign = true
                    )
                    binding.currentSummary.bindCurrentSummary(
                        weatherCode = forecast.weatherCode,
                        updatedAt = forecast.updatedAt
                    )
                    binding.currentDetails.text = context.formatCurrentDetails(
                        apparentTemperature = forecast.apparentTemperature,
                        windSpeed = forecast.currentWindSpeed
                    )
                }
            }
        }
    }
}
