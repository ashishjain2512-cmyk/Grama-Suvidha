package com.example.grama_suvidha

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.lifecycle.ViewModelProvider
import com.example.grama_suvidha.data.AppDatabase
import com.example.grama_suvidha.databinding.DialogReportIssueBinding
import com.example.grama_suvidha.repository.ProjectRepository
import com.example.grama_suvidha.viewmodel.ProjectViewModel
import com.example.grama_suvidha.viewmodel.ProjectViewModelFactory
import com.google.android.material.bottomsheet.BottomSheetDialogFragment

class ReportIssueDialog() : BottomSheetDialogFragment() {

    private var _binding: DialogReportIssueBinding? = null
    private val binding get() = _binding!!
    private lateinit var viewModel: ProjectViewModel
    private var projectId: String = ""

    companion object {
        private const val ARG_PROJECT_ID = "project_id"

        fun newInstance(projectId: String): ReportIssueDialog {
            val fragment = ReportIssueDialog()
            val args = Bundle()
            args.putString(ARG_PROJECT_ID, projectId)
            fragment.arguments = args
            return fragment
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        projectId = arguments?.getString(ARG_PROJECT_ID) ?: ""
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = DialogReportIssueBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val dao = AppDatabase.getDatabase(requireContext()).projectDao()
        val repository = ProjectRepository(dao, requireContext())
        val factory = ProjectViewModelFactory(repository)
        viewModel = ViewModelProvider(this, factory)[ProjectViewModel::class.java]

        binding.btnSubmitIssue.setOnClickListener {
            val issueText = binding.etIssueDescription.text.toString()
            if (issueText.isNotEmpty()) {
                viewModel.reportIssue(projectId, issueText)
                Toast.makeText(requireContext(), getString(R.string.issue_reported_success), Toast.LENGTH_SHORT).show()
                dismiss() // Closes the bottom sheet automatically
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}