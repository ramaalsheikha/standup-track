package com.example.standuptrackapp.presentation.forgetpassword

import android.os.Bundle
import android.util.Log
import android.util.Patterns
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.example.standuptrackapp.R
import com.example.standuptrackapp.databinding.FragmentForgetPasswordOneBinding
import com.example.standuptrackapp.utils.Resource
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class ForgetPasswordOneFragment : Fragment() {

    private var _binding: FragmentForgetPasswordOneBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ForgotPasswordViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentForgetPasswordOneBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupTextWatchers()
        observeForgotPasswordState()
        setupListeners()
    }

    private fun setupListeners() {
        binding.btnSendResetLink.setOnClickListener {
            binding.tilEmail.error = null
            val email = binding.etEmail.text.toString().trim()
            if (validateEmail(email)) {
                viewModel.sendResetLink(email)
            }
        }
        binding.btnBackToSignIn.setOnClickListener { findNavController().navigateUp() }
    }

    private fun validateEmail(email: String): Boolean {
        return when {
            email.isEmpty() -> {
                binding.tilEmail.error = getString(R.string.err_email_required); false
            }
            !Patterns.EMAIL_ADDRESS.matcher(email).matches() -> {
                binding.tilEmail.error = getString(R.string.err_email_invalid); false
            }
            email.length > 100 -> {
                binding.tilEmail.error = getString(R.string.err_email_long); false
            }
            else -> {
                binding.tilEmail.error = null; true
            }
        }
    }

    private fun setupTextWatchers() {
        binding.etEmail.addTextChangedListener {
            binding.tilEmail.error = null
            updateSendButtonState()
        }
    }

    private fun updateSendButtonState() {
        val enabled = binding.etEmail.text.toString().trim().isNotEmpty()
        binding.btnSendResetLink.isEnabled = enabled
        binding.btnSendResetLink.backgroundTintList =
            if (enabled) requireContext().getColorStateList(R.color.btn_primary)
            else         requireContext().getColorStateList(R.color.disabled_button)
    }

    private fun observeForgotPasswordState() {
        viewModel.forgotPasswordState.observe(viewLifecycleOwner) { result ->
            when (result) {
                is Resource.Loading -> showLoading(true)
                is Resource.Success -> {
                    showLoading(false)
                    val response = result.data
                    val msg = if (response?.otp != null)
                        getString(R.string.toast_otp_sent_format, response.otp)
                    else
                        getString(R.string.toast_reset_link_sent)
                    Toast.makeText(requireContext(), msg, Toast.LENGTH_LONG).show()
                    findNavController().navigate(R.id.nav_forget_password_two)
                }
                is Resource.Error -> {
                    showLoading(false)
                    val msg = when {
                        result.message?.contains(getString(R.string.not_found), ignoreCase = true) == true -> getString(R.string.err_email_not_found)
                        result.message?.contains(getString(R.string.network),   ignoreCase = true) == true -> getString(R.string.err_network)
                        result.message?.contains(getString(R.string.timeout),   ignoreCase = true) == true -> getString(R.string.err_timeout)
                        else -> result.message ?: getString(R.string.err_server)
                    }
                    Toast.makeText(requireContext(), msg, Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    private fun showLoading(isLoading: Boolean) {
        binding.btnSendResetLink.isEnabled = !isLoading
        binding.btnSendResetLink.text = if (isLoading) getString(R.string.btn_sending)
        else           getString(R.string.btn_send_reset)
        binding.etEmail.isEnabled         = !isLoading
        binding.btnBackToSignIn.isEnabled = !isLoading
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}