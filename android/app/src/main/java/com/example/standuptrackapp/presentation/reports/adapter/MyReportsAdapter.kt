package com.example.standuptrackapp.presentation.reports.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.standuptrackapp.R
import com.example.standuptrackapp.data.remote.dto.DailyReportResponse
import com.example.standuptrackapp.databinding.ItemReportCardBinding
import com.example.standuptrackapp.utils.ResourceProvider
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import javax.inject.Inject

class MyReportsAdapter @Inject constructor(
    private val resourceProvider: ResourceProvider,
    private val onItemClick: (DailyReportResponse) -> Unit
) : ListAdapter<DailyReportResponse, MyReportsAdapter.ReportViewHolder>(DiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ReportViewHolder {
        val binding = ItemReportCardBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ReportViewHolder(binding, resourceProvider, onItemClick)
    }

    override fun onBindViewHolder(holder: ReportViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class ReportViewHolder(
        private val binding: ItemReportCardBinding,
        private val resourceProvider: ResourceProvider,
        private val onItemClick: (DailyReportResponse) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(report: DailyReportResponse) {
            binding.apply {
                tvDate.text     = formatDate(report.reportDate)
                tvUserName.text = resourceProvider.getString(R.string.label_you)

                // Absent reports show "0h" and a short absent message
                if (report.isAbsent) {
                    tvProductiveHours.text = resourceProvider.getString(
                        R.string.report_hours_format, "0"
                    )
                    tvDescription.text = resourceProvider.getString(
                        R.string.absent_reason_prefix
                    ) + (report.absentReason ?: resourceProvider.getString(R.string.no_absent_reason))
                } else {
                    tvProductiveHours.text = resourceProvider.getString(
                        R.string.report_hours_format, report.productiveHours.toString()
                    )
                    tvDescription.text = if (report.whatDidIDo.length > 100)
                        report.whatDidIDo.take(100) + resourceProvider.getString(R.string.report_description_suffix)
                    else
                        report.whatDidIDo
                }

                // Badges
                tvBadgeAbsent.visibility  = if (report.isAbsent) View.VISIBLE else View.GONE
                tvBadgePrivate.visibility = if (report.isPrivate) View.VISIBLE else View.GONE

                root.setOnClickListener { onItemClick(report) }
            }
        }

        private fun formatDate(dateString: String): String = try {
            LocalDate.parse(dateString)
                .format(DateTimeFormatter.ofPattern(resourceProvider.getString(R.string.eeee_mmm_d_yyyy)))
        } catch (e: Exception) { dateString }
    }

    private class DiffCallback : DiffUtil.ItemCallback<DailyReportResponse>() {
        override fun areItemsTheSame(oldItem: DailyReportResponse, newItem: DailyReportResponse) =
            oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: DailyReportResponse, newItem: DailyReportResponse) =
            oldItem == newItem
    }
}
