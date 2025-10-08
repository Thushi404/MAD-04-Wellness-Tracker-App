package com.sliit.habitapp

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.card.MaterialCardView
import java.text.SimpleDateFormat
import java.util.*

class ReportsAdapter(
    private val reports: List<ReportsFragment.ReportItem>,
    private val onReportClick: (ReportsFragment.ReportItem) -> Unit
) : RecyclerView.Adapter<ReportsAdapter.ReportViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ReportViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_report, parent, false)
        return ReportViewHolder(view)
    }

    override fun onBindViewHolder(holder: ReportViewHolder, position: Int) {
        val report = reports[position]
        holder.bind(report)
    }

    override fun getItemCount(): Int = reports.size

    inner class ReportViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val reportCard: MaterialCardView = itemView.findViewById(R.id.reportCard)
        private val tvTitle: TextView = itemView.findViewById(R.id.tvTitle)
        private val tvType: TextView = itemView.findViewById(R.id.tvType)
        private val tvDate: TextView = itemView.findViewById(R.id.tvDate)
        private val tvSize: TextView = itemView.findViewById(R.id.tvSize)
        private val ivIcon: ImageView = itemView.findViewById(R.id.ivIcon)

        fun bind(report: ReportsFragment.ReportItem) {
            tvTitle.text = report.title
            tvType.text = report.type.displayName
            tvDate.text = formatDate(report.createdAt)
            tvSize.text = formatFileSize(report.fileSize)
            
            // Set icon based on report type
            val iconRes = when (report.type) {
                ReportsFragment.ReportType.WEEKLY -> R.drawable.ic_habits
                ReportsFragment.ReportType.MONTHLY -> R.drawable.ic_mood
                ReportsFragment.ReportType.CSV -> R.drawable.ic_edit
                ReportsFragment.ReportType.JSON -> R.drawable.ic_visibility
                ReportsFragment.ReportType.BACKUP -> R.drawable.settings
                ReportsFragment.ReportType.OTHER -> R.drawable.transaction
            }
            ivIcon.setImageResource(iconRes)
            
            // Set card color based on type
            val cardColor = when (report.type) {
                ReportsFragment.ReportType.WEEKLY -> R.color.wellness_primary_light
                ReportsFragment.ReportType.MONTHLY -> R.color.wellness_secondary_light
                ReportsFragment.ReportType.CSV -> R.color.wellness_success_light
                ReportsFragment.ReportType.JSON -> R.color.wellness_info_light
                ReportsFragment.ReportType.BACKUP -> R.color.wellness_warning_light
                ReportsFragment.ReportType.OTHER -> R.color.wellness_surface
            }
            reportCard.setCardBackgroundColor(ContextCompat.getColor(itemView.context, cardColor))
            
            // Set click listener
            reportCard.setOnClickListener {
                onReportClick(report)
            }
        }

        private fun formatDate(timestamp: Long): String {
            val dateFormat = SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault())
            return dateFormat.format(Date(timestamp))
        }

        private fun formatFileSize(bytes: Long): String {
            return when {
                bytes < 1024 -> "$bytes B"
                bytes < 1024 * 1024 -> "${bytes / 1024} KB"
                bytes < 1024 * 1024 * 1024 -> "${bytes / (1024 * 1024)} MB"
                else -> "${bytes / (1024 * 1024 * 1024)} GB"
            }
        }
    }
}
