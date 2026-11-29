package com.example.standuptrackapp.presentation.reports

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.standuptrackapp.R
import com.example.standuptrackapp.data.local.UserPreferences
import com.example.standuptrackapp.data.remote.dto.DailyReportRequest
import com.example.standuptrackapp.data.remote.dto.DailyReportResponse
import com.example.standuptrackapp.data.remote.dto.ReportCommentResponse
import com.example.standuptrackapp.databinding.FragmentReportsDetailsBinding
import com.example.standuptrackapp.domain.model.Role
import com.example.standuptrackapp.utils.Resource
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.textfield.TextInputEditText
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

@AndroidEntryPoint
class ReportsDetailsFragment : Fragment() {

    private var _binding: FragmentReportsDetailsBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ReportDetailsViewModel by viewModels()
    private var reportId: String? = null

    // Always compare against hardcoded constant, never a localized string
    private var reportSource: String = "MY_REPORTS"

    private lateinit var userPreferences: UserPreferences
    private var isEditMode = false
    private var currentReport: DailyReportResponse? = null
    private var callerRole: Role = Role.TEAM_MEMBER
    private var callerUserId: String? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentReportsDetailsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        userPreferences = UserPreferences(requireContext())
        reportId    = arguments?.getString(getString(R.string.report_id))
        reportSource = arguments?.getString(getString(R.string.report_source)) ?: "MY_REPORTS"

        if (reportId == null) {
            Snackbar.make(binding.root, getString(R.string.error_report_not_found), Snackbar.LENGTH_SHORT).show()
            findNavController().navigateUp()
            return
        }

        lifecycleScope.launch {
            val userRole = userPreferences.userRole.first() ?: "TEAM_MEMBER"
            callerRole   = Role.fromString(userRole)
            callerUserId = userPreferences.userId.first()
            setupButtonsForRole(callerRole)
            // Show feedback input only for OWNER and TEAM_LEAD
            binding.layoutFeedbackInput.visibility =
                if (callerRole == Role.OWNER || callerRole == Role.TEAM_LEAD) View.VISIBLE else View.GONE
        }

        setupListeners()
        observeViewModel()
        viewModel.loadReportDetails(reportId!!)
        viewModel.loadComments(reportId!!)
    }

    // ─── Button visibility ────────────────────────────────────────────────────

    private fun setupButtonsForRole(role: Role) {
        binding.apply {
            when {
                role == Role.OWNER -> {
                    // Owner can edit hours and delete any report (shown after data loads)
                    btnEditHours.visibility  = View.VISIBLE
                    btnEditReport.visibility = View.GONE
                    btnDelete.visibility     = View.GONE
                }
                role == Role.TEAM_LEAD && reportSource == "TEAM_REPORTS" -> {
                    // Team Lead can edit hours and delete any report (shown after data loads)
                    btnEditHours.visibility  = View.VISIBLE
                    btnEditReport.visibility = View.GONE
                    btnDelete.visibility     = View.GONE
                }
                else -> {
                    // Team member can edit/delete their own report only —
                    // actual visibility is decided once the report loads (see updateDeleteButtonForReport)
                    btnEditHours.visibility  = View.GONE
                    btnEditReport.visibility = View.GONE
                    btnDelete.visibility     = View.GONE
                }
            }
        }
    }

    // ─── Listeners ────────────────────────────────────────────────────────────

    private fun setupListeners() {
        binding.ivBack.setOnClickListener {
            if (isEditMode) exitEditMode() else findNavController().navigateUp()
        }
        binding.btnEditHours.setOnClickListener { showEditHoursDialog() }
        binding.btnEditReport.setOnClickListener { enterEditMode() }
        binding.btnDelete.setOnClickListener { showDeleteConfirmationDialog() }
        binding.btnSave.setOnClickListener { saveEditedReport() }
        binding.btnCancelEdit.setOnClickListener { exitEditMode() }

        binding.layoutWorkDetailsHeader.setOnClickListener {
            val card  = binding.cardEditWorkDetails
            val arrow = binding.ivExpandArrow
            if (card.visibility == View.GONE) {
                card.visibility = View.VISIBLE
                arrow.animate().rotation(180f).setDuration(200).start()
            } else {
                card.visibility = View.GONE
                arrow.animate().rotation(0f).setDuration(200).start()
            }
        }

        binding.radioGroupStandup.setOnCheckedChangeListener { _, checkedId ->
            binding.tilEditMissedReason.visibility =
                if (checkedId == R.id.radioMissed) View.VISIBLE else View.GONE
        }

        binding.btnSubmitFeedback.setOnClickListener {
            val content = binding.etFeedbackInput.text.toString().trim()
            if (content.isBlank()) {
                binding.tilFeedbackInput.error = getString(R.string.error_feedback_empty)
                return@setOnClickListener
            }
            binding.tilFeedbackInput.error = null
            reportId?.let { id -> viewModel.addComment(id, content) }
        }
    }

    // ─── Edit mode ────────────────────────────────────────────────────────────

    private fun enterEditMode() {
        isEditMode = true
        val report = currentReport ?: return

        binding.etEditWhatDidIDo.setText(report.whatDidIDo)
        binding.etEditWhatWillIDo.setText(report.whatWillIDo)
        binding.etEditBlockers.setText(report.blockers ?: "")
        binding.etEditProductiveHours.setText(report.productiveHours.toString())

        when (report.scheduleType.uppercase()) {
            "PART_TIME" -> binding.radioPartTime.isChecked = true
            "FLEXIBLE"  -> binding.radioFlexible.isChecked = true
            else        -> binding.radioFullTime.isChecked = true
        }
        when (report.workLocation.uppercase()) {
            "OFFICE" -> binding.radioOffice.isChecked = true
            "HYBRID" -> binding.radioHybrid.isChecked = true
            else     -> binding.radioRemote.isChecked = true
        }
        when (report.attendedStandup.uppercase()) {
            "MISSED" -> {
                binding.radioMissed.isChecked = true
                binding.tilEditMissedReason.visibility = View.VISIBLE
                binding.etEditMissedReason.setText(report.missedReason ?: "")
            }
            "LATE"   -> binding.radioLate.isChecked = true
            else     -> binding.radioAttended.isChecked = true
        }

        binding.layoutViewMode.visibility = View.GONE
        binding.layoutEditMode.visibility = View.VISIBLE
        binding.btnEditReport.visibility  = View.GONE
        binding.btnDelete.visibility      = View.GONE
        binding.btnSave.visibility        = View.VISIBLE
        binding.btnCancelEdit.visibility  = View.VISIBLE
        binding.tvTitle.text              = getString(R.string.edit_report)
        binding.tvSubtitleToolbar.text    = getString(R.string.make_changes_below)
    }

    private fun exitEditMode() {
        isEditMode = false
        binding.layoutViewMode.visibility    = View.VISIBLE
        binding.layoutEditMode.visibility    = View.GONE
        binding.btnSave.visibility           = View.GONE
        binding.btnCancelEdit.visibility     = View.GONE
        binding.tvTitle.text                 = getString(R.string.daily_report)
        binding.tvSubtitleToolbar.text       = ""
        binding.cardEditWorkDetails.visibility = View.GONE
        binding.ivExpandArrow.rotation       = 0f

        // Restore button visibility based on role
        setupButtonsForRole(callerRole)
        // Re-apply delete visibility based on report data
        currentReport?.let { updateDeleteButtonForReport(it) }
    }

    private fun saveEditedReport() {
        val whatDidIDo  = binding.etEditWhatDidIDo.text.toString().trim()
        val whatWillIDo = binding.etEditWhatWillIDo.text.toString().trim()
        val blockers    = binding.etEditBlockers.text.toString().trim()
        val hoursStr    = binding.etEditProductiveHours.text.toString().trim()

        if (whatDidIDo.isBlank()) {
            binding.tilEditWhatDidIDo.error = getString(R.string.error_field_required)
            return
        }
        if (whatWillIDo.isBlank()) {
            binding.tilEditWhatWillIDo.error = getString(R.string.error_field_required)
            return
        }
        val hoursError = viewModel.validateHours(hoursStr)
        if (hoursError != null) {
            binding.tilEditProductiveHours.error = hoursError
            return
        }
        binding.tilEditWhatDidIDo.error      = null
        binding.tilEditWhatWillIDo.error     = null
        binding.tilEditProductiveHours.error = null

        val scheduleType = when (binding.radioGroupScheduleType.checkedRadioButtonId) {
            R.id.radioPartTime -> "PART_TIME"
            R.id.radioFlexible -> "FLEXIBLE"
            else               -> "FULL_TIME"
        }
        val workLocation = when (binding.radioGroupWorkLocation.checkedRadioButtonId) {
            R.id.radioOffice -> "OFFICE"
            R.id.radioHybrid -> "HYBRID"
            else             -> "REMOTE"
        }
        val standup = when (binding.radioGroupStandup.checkedRadioButtonId) {
            R.id.radioMissed -> "MISSED"
            R.id.radioLate   -> "LATE"
            else             -> "ATTENDED"
        }
        val missedReason = if (standup == "MISSED") {
            val value = binding.etEditMissedReason.text.toString().trim()
            if (value.isBlank()) {
                binding.tilEditMissedReason.error = getString(R.string.error_missed_reason_required)
                binding.etEditMissedReason.requestFocus()
                return
            }
            if (value.length < 10) {
                binding.tilEditMissedReason.error = getString(R.string.error_missed_reason_too_short)
                binding.etEditMissedReason.requestFocus()
                return
            }
            binding.tilEditMissedReason.error = null
            value
        } else {
            binding.tilEditMissedReason.error = null
            null
        }

        val reportDate = currentReport?.reportDate ?: LocalDate.now().toString()

        val request = DailyReportRequest(
            reportDate      = reportDate,
            whatDidIDo      = whatDidIDo,
            whatWillIDo     = whatWillIDo,
            blockers        = blockers.ifBlank { null },
            productiveHours = hoursStr.toDouble(),
            scheduleType    = scheduleType,
            workLocation    = workLocation,
            attendedStandup = standup,
            missedReason    = missedReason,
            isAbsent        = currentReport?.isAbsent ?: false,
            absentReason    = currentReport?.absentReason,
            isPrivate       = currentReport?.isPrivate ?: false
        )
        reportId?.let { id -> viewModel.updateReport(id, request) }
    }

    // ─── Dialogs ──────────────────────────────────────────────────────────────

    private fun showEditHoursDialog() {
        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_edit_hours, null)
        val etHours = dialogView.findViewById<TextInputEditText>(R.id.etProductiveHours)
        etHours.setText(currentReport?.productiveHours?.toString() ?: "")

        MaterialAlertDialogBuilder(requireContext())
            .setTitle(getString(R.string.edit_hours))
            .setView(dialogView)
            .setPositiveButton(getString(R.string.save)) { _, _ ->
                val hours = etHours.text.toString()
                val error = viewModel.validateHours(hours)
                if (error == null) {
                    reportId?.let { id -> viewModel.updateProductiveHours(id, hours.toDouble()) }
                } else {
                    Snackbar.make(binding.root, error, Snackbar.LENGTH_LONG).show()
                }
            }
            .setNegativeButton(getString(R.string.cancel), null)
            .create().show()
    }

    private fun showDeleteConfirmationDialog() {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(getString(R.string.delete_report_title))
            .setMessage(getString(R.string.delete_report_message))
            .setPositiveButton(getString(R.string.delete)) { _, _ ->
                reportId?.let { id -> viewModel.deleteReport(id) }
            }
            .setNegativeButton(getString(R.string.cancel), null)
            .create().show()
    }

    // ─── ViewModel observers ──────────────────────────────────────────────────

    private fun observeViewModel() {
        viewModel.reportState.observe(viewLifecycleOwner) { result ->
            when (result) {
                is Resource.Loading -> showLoading(true)
                is Resource.Success -> {
                    showLoading(false)
                    result.data?.let { report ->
                        currentReport = report
                        bindReportData(report)
                        updateDeleteButtonForReport(report)
                    }
                }
                is Resource.Error -> {
                    showLoading(false)
                    Snackbar.make(binding.root, result.message ?: getString(R.string.error_loading_data), Snackbar.LENGTH_LONG).show()
                }
            }
        }

        viewModel.updateHoursState.observe(viewLifecycleOwner) { result ->
            when (result) {
                is Resource.Loading -> binding.btnEditHours.isEnabled = false
                is Resource.Success -> {
                    binding.btnEditHours.isEnabled = true
                    Snackbar.make(binding.root, getString(R.string.success_hours_updated), Snackbar.LENGTH_SHORT).show()
                }
                is Resource.Error -> {
                    binding.btnEditHours.isEnabled = true
                    Snackbar.make(binding.root, result.message ?: getString(R.string.error_loading_data), Snackbar.LENGTH_LONG).show()
                }
            }
        }

        viewModel.updateReportState.observe(viewLifecycleOwner) { result ->
            when (result) {
                is Resource.Loading -> binding.btnSave.isEnabled = false
                is Resource.Success -> {
                    binding.btnSave.isEnabled = true
                    exitEditMode()
                    Snackbar.make(binding.root, getString(R.string.success_report_updated), Snackbar.LENGTH_SHORT).show()
                    reportId?.let { viewModel.loadReportDetails(it) }
                }
                is Resource.Error -> {
                    binding.btnSave.isEnabled = true
                    Snackbar.make(binding.root, result.message ?: getString(R.string.error_loading_data), Snackbar.LENGTH_LONG).show()
                }
            }
        }

        viewModel.deleteState.observe(viewLifecycleOwner) { result ->
            when (result) {
                is Resource.Loading -> binding.btnDelete.isEnabled = false
                is Resource.Success -> {
                    Snackbar.make(binding.root, getString(R.string.success_report_deleted), Snackbar.LENGTH_SHORT).show()
                    findNavController().navigateUp()
                }
                is Resource.Error -> {
                    binding.btnDelete.isEnabled = true
                    Snackbar.make(binding.root, result.message ?: getString(R.string.error_loading_data), Snackbar.LENGTH_LONG).show()
                }
            }
        }

        viewModel.commentsState.observe(viewLifecycleOwner) { result ->
            when (result) {
                is Resource.Loading -> { /* optionally show a small spinner */ }
                is Resource.Success -> {
                    val comments = result.data ?: emptyList()
                    renderComments(comments)
                }
                is Resource.Error -> {
                    // Non-fatal: just leave empty state visible
                }
            }
        }

        viewModel.addCommentState.observe(viewLifecycleOwner) { result ->
            when (result) {
                is Resource.Loading -> binding.btnSubmitFeedback.isEnabled = false
                is Resource.Success -> {
                    binding.btnSubmitFeedback.isEnabled = true
                    binding.etFeedbackInput.setText("")
                    Snackbar.make(binding.root, getString(R.string.success_feedback_added), Snackbar.LENGTH_SHORT).show()
                    // Comments are auto-reloaded by the ViewModel after success
                }
                is Resource.Error -> {
                    binding.btnSubmitFeedback.isEnabled = true
                    Snackbar.make(binding.root, result.message ?: getString(R.string.error_loading_data), Snackbar.LENGTH_LONG).show()
                }
            }
        }
    }

    // ─── Delete permission logic ──────────────────────────────────────────────

    private fun updateDeleteButtonForReport(report: DailyReportResponse) {
        when {
            callerRole == Role.OWNER -> {
                binding.btnDelete.visibility = if (!isEditMode) View.VISIBLE else View.GONE
            }
            callerRole == Role.TEAM_LEAD && reportSource == "TEAM_REPORTS" -> {
                binding.btnDelete.visibility = if (!isEditMode) View.VISIBLE else View.GONE
            }
            else -> {
                // TEAM_MEMBER / TRAINEE: only on their own report
                val isOwnReport = report.userId == callerUserId
                binding.btnEditReport.visibility = if (isOwnReport) View.VISIBLE else View.GONE
                binding.btnDelete.visibility     = if (isOwnReport && !isEditMode) View.VISIBLE else View.GONE
            }
        }
    }

    // ─── Bind data ────────────────────────────────────────────────────────────

    private fun bindReportData(report: DailyReportResponse) {
        binding.apply {
            tvUserName.text = report.userName
            tvRole.text     = Role.fromString(report.userRole).displayName(requireContext())
            tvDate.text     = formatDate(report.reportDate)
            tvSubtitleToolbar.text = ""

            // ── Badges ────────────────────────────────────────────────────
            tvBadgeAbsent.visibility  = if (report.isAbsent) View.VISIBLE else View.GONE
            tvBadgePrivate.visibility = if (report.isPrivate) View.VISIBLE else View.GONE

            // ── Absent section ────────────────────────────────────────────
            if (report.isAbsent) {
                layoutAbsentSection.visibility = View.VISIBLE
                tvAbsentReason.text = report.absentReason
                    ?: getString(R.string.no_absent_reason)
                // Hide work content when absent
                layoutWorkContent.visibility = View.GONE
            } else {
                layoutAbsentSection.visibility = View.GONE
                layoutWorkContent.visibility   = View.VISIBLE
            }

            // ── Work content (only shown when NOT absent) ─────────────────
            tvWhatDidIDo.text  = report.whatDidIDo
            tvWhatWillIDo.text = report.whatWillIDo
            tvBlocks.text      = if (report.blockers.isNullOrBlank())
                getString(R.string.no_blockers) else report.blockers
            tvProductiveHours.text = "${report.productiveHours}h"

            tvScheduleType.text = when (report.scheduleType.uppercase()) {
                "FULL_TIME" -> getString(R.string.full_time)
                "PART_TIME" -> getString(R.string.part_time)
                "FLEXIBLE"  -> getString(R.string.flexible)
                else        -> report.scheduleType
            }
            tvWorkLocation.text = when (report.workLocation.uppercase()) {
                "OFFICE" -> getString(R.string.office)
                "REMOTE" -> getString(R.string.remote)
                "HYBRID" -> getString(R.string.hybrid)
                else     -> report.workLocation
            }

            tvStandupStatus.text = when (report.attendedStandup.uppercase()) {
                "ATTENDED" -> getString(R.string.attended)
                "MISSED"   -> getString(R.string.radio_missed)
                "LATE"     -> getString(R.string.radio_late)
                else       -> report.attendedStandup
            }
            if (report.attendedStandup.equals("ATTENDED", ignoreCase = true)) {
                tvStandupStatus.background =
                    ContextCompat.getDrawable(requireContext(), R.drawable.bg_badge_attended)
                tvStandupStatus.setTextColor(resources.getColor(R.color.gray_500, null))
            } else {
                tvStandupStatus.background =
                    ContextCompat.getDrawable(requireContext(), R.drawable.bg_badge_missed)
                tvStandupStatus.setTextColor(resources.getColor(R.color.error, null))
            }

            val isMissed  = report.attendedStandup.equals("MISSED", ignoreCase = true)
            val hasReason = !report.missedReason.isNullOrEmpty()
            tvMissedReasonLabel.visibility = if (isMissed && hasReason) View.VISIBLE else View.GONE
            tvMissedReason.visibility      = if (isMissed && hasReason) View.VISIBLE else View.GONE
            if (isMissed && hasReason) tvMissedReason.text = report.missedReason

            tvSubmittedAt.text = getString(R.string.submitted_at_format, formatDateTime(report.submittedAt))
            if (report.updatedAt != null) {
                tvUpdatedAt.visibility = View.VISIBLE
                tvUpdatedAt.text = getString(R.string.updated_at_format, formatDateTime(report.updatedAt))
            } else {
                tvUpdatedAt.visibility = View.GONE
            }
        }
    }

    // ─── Comments rendering ───────────────────────────────────────────────────

    private fun renderComments(comments: List<ReportCommentResponse>) {
        val container = binding.layoutCommentsList
        container.removeAllViews()

        if (comments.isEmpty()) {
            binding.tvNoComments.visibility = View.VISIBLE
            return
        }
        binding.tvNoComments.visibility = View.GONE

        val inflater = LayoutInflater.from(requireContext())
        comments.forEach { comment ->
            val itemView = inflater.inflate(R.layout.item_comment, container, false)

            // Avatar initials (up to 2 words, first letter each)
            val initials = comment.userName
                .split(" ").filter { it.isNotBlank() }
                .take(2).joinToString("") { it.first().uppercaseChar().toString() }
            itemView.findViewById<TextView>(R.id.tvCommentAvatar).text = initials

            itemView.findViewById<TextView>(R.id.tvCommentAuthor).text = comment.userName

            // Role label
            itemView.findViewById<TextView>(R.id.tvCommentRole).text =
                when (comment.userRole.uppercase()) {
                    "OWNER"       -> getString(R.string.role_owner)
                    "TEAM_LEAD"   -> getString(R.string.role_team_lead)
                    "TEAM_MEMBER" -> getString(R.string.role_team_member)
                    else          -> comment.userRole
                }

            itemView.findViewById<TextView>(R.id.tvCommentContent).text = comment.content
            itemView.findViewById<TextView>(R.id.tvCommentDate).text =
                formatDateTime(comment.createdAt)

            container.addView(itemView)
        }
    }

    // ─── Helpers ──────────────────────────────────────────────────────────────

    private fun formatDate(dateString: String) = try {
        val locale = if (Locale.getDefault().language == "ar") Locale("ar") else Locale.ENGLISH
        LocalDate.parse(dateString)
            .format(DateTimeFormatter.ofPattern(getString(R.string.eeee_mmmm_d_yyyy), locale))
    } catch (e: Exception) { dateString }

    private fun formatDateTime(iso: String) = try {
        val locale = if (Locale.getDefault().language == "ar") Locale("ar") else Locale.ENGLISH
        LocalDateTime.parse(iso)
            .format(DateTimeFormatter.ofPattern(getString(R.string.mmm_d_yyyy_at_h_mm_a), locale))
    } catch (e: Exception) { iso }

    private fun showLoading(loading: Boolean) {
        val enabled = !loading
        binding.btnEditHours.isEnabled  = enabled
        binding.btnEditReport.isEnabled = enabled
        binding.btnDelete.isEnabled     = enabled
        binding.btnSave.isEnabled       = enabled
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
