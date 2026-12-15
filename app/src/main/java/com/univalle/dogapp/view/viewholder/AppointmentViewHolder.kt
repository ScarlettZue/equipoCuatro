package com.univalle.dogapp.view.viewholder

import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.univalle.dogapp.R
import com.univalle.dogapp.databinding.ItemAppointmentBinding
import com.univalle.dogapp.model.Appointment

class AppointmentViewHolder(
    private val binding: ItemAppointmentBinding,
    private val onItemClick: (appointmentId: Int) -> Unit
) : RecyclerView.ViewHolder(binding.root) {

    fun bind(appointment: Appointment) {
        val context = binding.root.context
        binding.tvDogName.text = appointment.dogName
        binding.tvSymptom.text = appointment.symptom
        binding.tvAppointmentTurn.text = context.getString(R.string.detail_turn, appointment.id)

        // Misma imagen que se guardó con la cita en Firestore.
        Glide.with(context)
            .load(appointment.photoUrl)
            .placeholder(android.R.drawable.ic_menu_gallery)
            .error(android.R.drawable.ic_menu_report_image)
            .into(binding.ivDogPhoto)

        // Criterio 5: clic en el ítem abre el Detalle de la Cita (HU 4.0).
        binding.cardAppointment.setOnClickListener {
            onItemClick(appointment.id)
        }
    }
}
