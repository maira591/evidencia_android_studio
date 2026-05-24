package com.taskmanager.ui.taskdetail

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import com.taskmanager.R
import com.taskmanager.data.db.entity.TaskStatus
import com.taskmanager.databinding.FragmentTaskDetailBinding
import com.taskmanager.ui.navigation.NavRoutes
import com.taskmanager.util.DateUtils
import kotlinx.coroutines.launch
import java.util.Calendar

/**
 * Fragment que muestra el detalle completo de una tarea.
 * Permite editar (navegando al formulario) y eliminar con confirmación.
 */
class TaskDetailFragment : Fragment() {

    private var _binding: FragmentTaskDetailBinding? = null
    private val binding get() = _binding!!

    private val args: TaskDetailFragmentArgs by navArgs()
    private val viewModel: TaskDetailViewModel by viewModels {
        TaskDetailViewModel.Factory(args.taskId)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTaskDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupListeners()
        observeViewModel()
    }

    private fun setupListeners() {
        binding.btnEdit.setOnClickListener {
            val action = NavRoutes.taskForm(args.taskId)
            findNavController().navigate(action)
        }

        binding.btnDelete.setOnClickListener {
            MaterialAlertDialogBuilder(requireContext())
                .setTitle("Eliminar Tarea")
                .setMessage("¿Estás seguro de eliminar esta tarea?")
                .setPositiveButton("Eliminar") { _, _ ->
                    viewModel.deleteTask()
                }
                .setNegativeButton("Cancelar", null)
                .show()
        }
    }

    private fun observeViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    if (state.isDeleted) {
                        findNavController().navigateUp()
                        return@collect
                    }

                    state.task?.let { task ->
                        binding.apply {
                            tvDetailTitle.text = task.title
                            tvDetailDescription.text = task.description.ifBlank { "Sin descripción" }
                            tvDetailType.text = task.type
                            tvDetailPriority.text = task.priority
                            tvDetailStatus.text = task.status
                            tvDetailDueDate.text = DateUtils.formatDate(task.dueDate)
                            tvDetailCreatedAt.text = DateUtils.formatDateTime(task.createdAt)

                            // Indicador de vencimiento
                            val isOverdue = DateUtils.isOverdue(
                                task.dueDate,
                                task.status == TaskStatus.COMPLETED
                            )
                            tvOverdueLabel.visibility = if (isOverdue) View.VISIBLE else View.GONE
                        }
                    }

                    state.message?.let { msg ->
                        Snackbar.make(binding.root, msg, Snackbar.LENGTH_SHORT).show()
                        viewModel.clearMessage()
                    }
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
