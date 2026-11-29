package com.example.standuptrackapp.presentation.settings

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.standuptrackapp.R
import com.example.standuptrackapp.databinding.FragmentHelpSupportBinding
import com.example.standuptrackapp.utils.Resource
import com.google.android.material.snackbar.Snackbar
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class HelpSupportFragment : Fragment() {

    private var _binding: FragmentHelpSupportBinding? = null
    private val binding get() = _binding!!
    private val viewModel: HelpSupportViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHelpSupportBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnBack.setOnClickListener { findNavController().navigateUp() }

        binding.btnSendMessage.setOnClickListener {
            val title = binding.etIssueTitle.text.toString().trim()
            val message = binding.etIssueMessage.text.toString().trim()

            if (title.isBlank()) {
                binding.tilIssueTitle.error = getString(R.string.error_field_required)
                return@setOnClickListener
            }
            if (message.length < 20) {
                binding.tilIssueMessage.error =
                    getString(R.string.error_message_too_short)
                return@setOnClickListener
            }

            binding.tilIssueTitle.error = null
            binding.tilIssueMessage.error = null
            viewModel.sendSupportMessage(title, message)
        }

        observeViewModel()
    }

    private fun observeViewModel() {
        viewModel.sendState.observe(viewLifecycleOwner) { result ->
            when (result) {
                is Resource.Loading -> {
                    binding.btnSendMessage.isEnabled = false
                    binding.btnSendMessage.text = getString(R.string.loading)
                }

                is Resource.Success -> {
                    binding.btnSendMessage.isEnabled = true
                    binding.btnSendMessage.text = getString(R.string.btn_send)
                    binding.etIssueTitle.text?.clear()
                    binding.etIssueMessage.text?.clear()
                    Snackbar.make(
                        binding.root,
                        getString(R.string.success_message_sent),
                        Snackbar.LENGTH_SHORT
                    ).show()
                    viewModel.resetState()
                }

                is Resource.Error -> {
                    binding.btnSendMessage.isEnabled = true
                    binding.btnSendMessage.text = getString(R.string.btn_send)
                    Snackbar.make(
                        binding.root,
                        result.message ?: getString(R.string.error_loading_data),
                        Snackbar.LENGTH_LONG
                    ).show()
                    viewModel.resetState()
                }

                null -> Unit
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
