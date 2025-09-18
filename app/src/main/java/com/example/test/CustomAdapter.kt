package com.example.test

import android.content.res.Resources
import android.os.Build
import android.util.Log
import android.util.Log.e
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import kotlinx.serialization.InternalSerializationApi
import android.widget.Button
import android.widget.LinearLayout
import androidx.annotation.RequiresApi
import android.content.Context
import androidx.core.content.ContentProviderCompat.requireContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class CustomAdapter @OptIn(InternalSerializationApi::class) constructor(
    private var stopList: List<BusStop>
): RecyclerView.Adapter<CustomAdapter.ViewHolder>() {
    @RequiresApi(Build.VERSION_CODES.O)
    @OptIn(InternalSerializationApi::class)
    inner class ViewHolder(itemView: View): RecyclerView.ViewHolder(itemView) {
        //provide a direct reference to each view inside a data item
        val stopNameView: TextView = itemView.findViewById(R.id.stop_name)
        val timingsContainer: LinearLayout = itemView.findViewById(R.id.servicesContainer)
        val refreshStopButton: Button = itemView.findViewById(R.id.RefreshStopBtn)

        init {
            itemView.setOnClickListener {
                val pos = absoluteAdapterPosition
                if (pos != RecyclerView.NO_POSITION) {
                    stopList[pos].isExpanded = !stopList[pos].isExpanded
                    notifyItemChanged(pos)

                    if (stopList[pos].isExpanded && stopList[pos].serviceTimings?.values == mutableListOf("nil", "nil", "nil")) {
                        refreshStop(pos, stopList[pos])
                    }
                }
            }

            refreshStopButton.setOnClickListener {
                val pos = absoluteAdapterPosition
                if (pos != RecyclerView.NO_POSITION) {
                    refreshStop(pos, stopList[pos])
                }
            }
        }

        @RequiresApi(Build.VERSION_CODES.O)
        private fun refreshStop(position: Int, stop: BusStop) {
            refreshStopButton.isEnabled = false //disable while loading
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    Log.d("API", "Refresh button pressed, calling API.")
                    val timingResult = RetrofitClient.busArrivalAPICaller.getBusArrival(stop.id, null)
                    var transformedResult: ReturnTimings
                    if (timingResult.isSuccessful) {
                        Log.d("API", "Successfully obtained response.")
                        var data = timingResult.body()!!
                        transformedResult = transformResultToReturnTimings(data)
                        stop.serviceTimings = transformedResult.serviceTimes
                    }

                    withContext(Dispatchers.Main) {
                        refreshStopButton.isEnabled = true
                        notifyItemChanged(position)
                    }
                }
                catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
    }
    //create new views (invoked by layout manager)
    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        //create new view, which defines UI of the list item
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_stop, parent, false)
        return ViewHolder(view)
    }

    @RequiresApi(Build.VERSION_CODES.O)
    @OptIn(InternalSerializationApi::class)
    override fun onBindViewHolder(viewHolder: ViewHolder, position: Int) {
        //get element from dataset at this position, replace contents of the view with that element
        val stop: BusStop = stopList[position]
        val stopName = viewHolder.stopNameView
        val formattedName = "${stop.id}  -  ${stop.name}"
        stopName.text = formattedName

        if (stop.isExpanded) {
            viewHolder.timingsContainer.visibility = View.VISIBLE
            viewHolder.refreshStopButton.visibility = View.VISIBLE
            viewHolder.timingsContainer.removeAllViews()

            for ((service, timings) in stop.serviceTimings!!) {
                val service = TextView(viewHolder.itemView.context).apply{
                    val formattedTimings = context.getString(R.string.service_timing_display, service, timings[0], timings[1], timings[2])
                    text = formattedTimings
                    setPadding(0,15,0,15)
                    textSize = 20f
                }
                viewHolder.timingsContainer.addView(service)
            }
        } else {
            viewHolder.timingsContainer.visibility = View.GONE
            viewHolder.refreshStopButton.visibility = View.GONE
        }
//        val button = viewHolder.refreshButton
//        button.setText(R.string.refresh_timing_button)

    }

    @OptIn(InternalSerializationApi::class)
    override fun getItemCount() = stopList.size

    @OptIn(InternalSerializationApi::class)
    fun updateData(newStops: List<BusStop>) {
        stopList = newStops
        notifyDataSetChanged()
    }

}


