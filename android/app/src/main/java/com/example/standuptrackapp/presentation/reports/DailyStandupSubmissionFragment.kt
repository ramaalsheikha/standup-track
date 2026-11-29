package com.example.standuptrackapp.presentation.reports

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.standuptrackapp.R
import com.example.standuptrackapp.data.local.UserPreferences
import com.example.standuptrackapp.databinding.FragmentDailyStandupSubmissionBinding
import com.example.standuptrackapp.utils.Resource
import com.google.android.material.snackbar.Snackbar
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@AndroidEntryPoint
class DailyStandupSubmissionFragment : Fragment() {

    private var _binding: FragmentDailyStandupSubmissionBinding? = null
    private val binding get() = _binding!!

    private val viewModel: DailyStandupViewModel by viewModels()
    private var isWorkDetailsExpanded = false
    private var isAbsentMode = false

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDailyStandupSubmissionBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Guard: OWNER cannot submit reports — redirect immediately
        lifecycleScope.launch {
            val role = UserPreferences(requireContext()).userRole.first()?.uppercase() ?: ""
            if (role == "OWNER") {
                Snackbar.make(binding.root, getString(R.string.owner_cannot_submit_report), Snackbar.LENGTH_SHORT).show()
                findNavController().navigateUp()
                return@launch
            }
            setupDate()
            setupTextValidation()
            setupListeners()
            observeViewModel()
        }
    }

    private fun setupDate() {
        val displayDateFormat = SimpleDateFormat("EEEE, MMMM d, yyyy", Locale.getDefault())
        binding.tvDate.text = displayDateFormat.format(Date())
    }

    private fun setupTextValidation() {
        binding.etWhatDidIDo.addTextChangedListener   { validateForm() }
        binding.etWhatWillIDo.addTextChangedListener  { validateForm() }
        binding.etProductiveHours.addTextChangedListener {
            validateProductiveHours()
            validateForm()
        }
        binding.etAbsentReason.addTextChangedListener  { validateForm() }
        binding.etMissedReason.addTextChangedListener  { validateForm() }
    }

    private fun validateProductiveHours() {
        val hours = binding.etProductiveHours.text.toString()
        binding.tilProductiveHours.error = viewModel.validateProductiveHours(hours)
    }

    private fun validateForm() {
        val valid = if (isAbsentMode) {
            binding.etAbsentReason.text.toString().isNotBlank()
        } else {
            val standupId = binding.radioGroupStandup.checkedRadioButtonId
            val needsReason = standupId == R.id.radioMissed || standupId == R.id.radioLate
            binding.etWhatDidIDo.text.toString().isNotBlank() &&
            binding.etWhatWillIDo.text.toString().isNotBlank() &&
            binding.etProductiveHours.text.toString().isNotBlank() &&
            binding.tilProductiveHours.error == null &&
            (!needsReason || binding.etMissedReason.text.toString().isNotBlank())
        }

        binding.btnSubmit.isEnabled = valid
        binding.btnSubmit.backgroundTintList =
            if (valid) requireContext().getColorStateList(R.color.primary_button)
            else       requireContext().getColorStateList(R.color.disabled_button)
    }

    private fun setupListeners() {
        binding.ivBack.setOnClickListener { findNavController().navigateUp() }
        binding.btnSubmit.setOnClickListener { submitReport() }

        // ── Absent toggle ────────────────────────────────────────────────
        binding.switchAbsent.setOnCheckedChangeListener { _, isChecked ->
            isAbsentMode = isChecked
            applyAbsentMode(isChecked)
        }

        // ── Work Details expand/collapse ─────────────────────────────────
        binding.layoutWorkDetailsHeader.setOnClickListener {
            isWorkDetailsExpanded = !isWorkDetailsExpanded
            if (isWorkDetailsExpanded) {
                binding.cardWorkDetails.visibility = View.VISIBLE
                binding.ivExpandArrow.animate().rotation(180f).setDuration(200).start()
            } else {
                binding.cardWorkDetails.visibility = View.GONE
                binding.ivExpandArrow.animate().rotation(0f).setDuration(200).start()
            }
        }

        // ── Standup missed/late reason toggle ──────────────────────────
        binding.radioGroupStandup.setOnCheckedChangeListener { _, checkedId ->
            if (checkedId == R.id.radioMissed || checkedId == R.id.radioLate) {
                binding.tilMissedReason.visibility = View.VISIBLE
            } else {
                binding.tilMissedReason.visibility = View.GONE
                binding.etMissedReason.text?.clear()
            }
            validateForm()
        }
    }

    /** Show/hide relevant cards depending on absent mode. */
    private fun applyAbsentMode(absent: Boolean) {
        val workVisibility   = if (absent) View.GONE else View.VISIBLE
        val absentVisibility = if (absent) View.VISIBLE else View.GONE

        // Work content hidden when absent
        binding.cardWhatDidIDo.visibility         = workVisibility
        binding.cardWhatWillIDo.visibility        = workVisibility
        binding.cardBlockers.visibility           = workVisibility
        binding.cardProductiveHours.visibility    = workVisibility
        binding.layoutWorkDetailsHeader.visibility = workVisibility
        binding.cardWorkDetails.visibility        = if (absent) View.GONE else
            if (isWorkDetailsExpanded) View.VISIBLE else View.GONE

        // Absent reason shown when absent
        binding.cardAbsentReason.visibility = absentVisibility

        validateForm()
    }

    private fun submitReport() {
        val apiDateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val reportDate    = apiDateFormat.format(Date())
        val isPrivate     = binding.switchPrivate.isChecked

        // ── Absent mode ──────────────────────────────────────────────────
        if (isAbsentMode) {
            val absentReason = binding.etAbsentReason.text.toString().trim()
            if (absentReason.isBlank()) {
                binding.tilAbsentReason.error = getString(R.string.this_field_is_required)
                binding.etAbsentReason.requestFocus()
                return
            }
            binding.tilAbsentReason.error = null

            viewModel.submitReport(
                reportDate      = reportDate,
                whatDidIDo      = "Absent today",
                whatWillIDo     = "Absent today",
                blockers        = null,
                productiveHours = 0.0,
                scheduleType    = "FULL_TIME",
                workLocation    = "REMOTE",
                attendedStandup = "MISSED",
                missedReason    = null,
                isAbsent        = true,
                absentReason    = absentReason,
                isPrivate       = isPrivate
            )
            return
        }

        // ── Normal mode ──────────────────────────────────────────────────
        val productiveHours = try {
            binding.etProductiveHours.text.toString().toDouble()
        } catch (e: NumberFormatException) { 0.0 }

        val whatDidIDo  = binding.etWhatDidIDo.text.toString().trim()
        val whatWillIDo = binding.etWhatWillIDo.text.toString().trim()
        val blockers    = binding.etBlockers.text.toString().trim()

        if (whatDidIDo.length < 20) {
            binding.tilWhatDidIDo.error = getString(R.string.error_min_20_chars)
            binding.etWhatDidIDo.requestFocus()
            return
        }
        if (whatWillIDo.length < 20) {
            binding.tilWhatWillIDo.error = getString(R.string.error_min_20_chars)
            binding.etWhatWillIDo.requestFocus()
            return
        }
        if (blockers.isNotBlank() && blockers.length < 20) {
            binding.tilBlockers.error = getString(R.string.error_min_20_chars)
            binding.etBlockers.requestFocus()
            return
        }
        binding.tilWhatDidIDo.error  = null
        binding.tilWhatWillIDo.error = null
        binding.tilBlockers.error    = null

        val scheduleType = when (binding.radioGroupScheduleType.checkedRadioButtonId) {
            R.id.radioFullTime -> "FULL_TIME"
            R.id.radioPartTime -> "PART_TIME"
            R.id.radioFlexible -> "FLEXIBLE"
            else               -> "FULL_TIME"
        }

        val workLocation = when (binding.radioGroupWorkLocation.checkedRadioButtonId) {
            R.id.radioOffice -> "OFFICE"
            R.id.radioRemote -> "REMOTE"
            R.id.radioHybrid -> "HYBRID"
            else             -> "REMOTE"
        }

        val attendedStandup = when (binding.radioGroupStandup.checkedRadioButtonId) {
            R.id.radioAttended -> "ATTENDED"
            R.id.radioMissed   -> "MISSED"
            R.id.radioLate     -> "LATE"
            else               -> "ATTENDED"
        }

        val missedReason = if (attendedStandup == "MISSED" || attendedStandup == "LATE") {
            val value = binding.etMissedReason.text.toString().trim()
            if (value.isBlank()) {
                binding.tilMissedReason.error = getString(R.string.error_missed_reason_required)
                binding.etMissedReason.requestFocus()
                return
            }
            if (value.length < 10) {
                binding.tilMissedReason.error = getString(R.string.error_missed_reason_too_short)
                binding.etMissedReason.requestFocus()
                return
            }
            binding.tilMissedReason.error = null
            value
        } else null

        viewModel.submitReport(
            reportDate      = reportDate,
            whatDidIDo      = whatDidIDo,
            whatWillIDo     = whatWillIDo,
            blockers        = blockers.ifEmpty { null },
            productiveHours = productiveHours,
            scheduleType    = scheduleType,
            workLocation    = workLocation,
            attendedStandup = attendedStandup,
            missedReason    = missedReason,
            isAbsent        = false,
            absentReason    = null,
            isPrivate       = isPrivate
        )
    }

    private fun observeViewModel() {
        viewModel.submitState.observe(viewLifecycleOwner) { result ->
            when (result) {
                is Resource.Loading -> {
                    binding.btnSubmit.isEnabled = false
                    binding.btnSubmit.text = getString(R.string.btn_submitting)
                }
                is Resource.Success -> {
                    binding.btnSubmit.isEnabled = true
                    binding.btnSubmit.text = getString(R.string.btn_submit_daily)
                    Snackbar.make(binding.root, getString(R.string.toast_submit_success), Snackbar.LENGTH_SHORT).show()
                    binding.root.postDelayed({ findNavController().navigateUp() }, 500)
                }
                is Resource.Error -> {
                    binding.btnSubmit.isEnabled = true
                    binding.btnSubmit.text = getString(R.string.btn_submit_daily)
                    Snackbar.make(
                        binding.root,
                        result.message ?: getString(R.string.err_server),
                        Snackbar.LENGTH_LONG
                    ).show()
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
