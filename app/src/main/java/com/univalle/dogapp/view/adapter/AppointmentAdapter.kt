package com.univalle.dogapp.view.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.univalle.dogapp.databinding.ItemAppointmentBinding
import com.univalle.dogapp.model.Appointment
import com.univalle.dogapp.view.viewholder.AppointmentViewHolder

/** Lista de citas del Home (HU 2.0). Usa directamente el modelo Appointment de Firestore. */
class AppointmentAdapter(
    private val onItemClick: (appointmentId: Int) -> Unit
) : RecyclerView.Adapter<AppointmentViewHolder>() {

    private var appointments: List<Appointment> = emptyList()

    fun updateList(newList: List<Appointment>) {
        this.appointments = newList
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AppointmentViewHolder {
        val binding = ItemAppointmentBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return AppointmentViewHolder(binding, onItemClick)
    }

    override fun onBindViewHolder(holder: AppointmentViewHolder, position: Int) {
        holder.bind(appointments[position])
    }

    override fun getItemCount(): Int = appointments.size
}
