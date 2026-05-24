package com.taskmanager.ui.tasklist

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
import com.google.android.material.chip.Chip
import com.google.android.material.snackbar.Snackbar
import com.taskmanager.R
import com.taskmanager.databinding.FragmentTaskListBinding
import com.taskmanager.ui.navigation.NavRoutes
import kotlinx.coroutines.launch

/**
 * Fragment principal que muestra la lista de tareas.
 * Incluye filtros por estado y tipo, FAB para crear tareas,
 * y maneja la navegación a detalle y formulario.
 */
class TaskListFragment : Fragment() {

    private var _binding: FragmentTaskListBinding? = null
    private val binding get() = _binding!!

    private val viewModel: TaskListViewModel by viewModels {
        TaskListViewModel.Factory()
    }

    private lateinit var adapter: TaskListAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTaskListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        setupFab()
        setupFilterChips()
        observeViewModel()
    }

    private fun setupRecyclerView() {
        adapter = TaskListAdapter(
            onTaskClick = { task ->
                val action = NavRoutes.taskDetail(task.id)
                findNavController().navigate(action)
            },
            onStatusToggle = { task ->
                viewModel.toggleStatus(task)
            }
        )
        binding.rvTasks.adapter = adapter
    }

    private fun setupFab() {
        binding.fabAddTask.setOnClickListener {
            findNavController().navigate(NavRoutes.taskForm())
        }
    }

    private fun setupFilterChips() {
        // Chips de filtro por estado
        viewModel.statusOptions.forEach { status ->
            val chip = layoutInflater.inflate(
                R.layout.item_filter_chip,
                binding.chipGroupStatus,
                false
            ) as Chip
            chip.text = status
            chip.isChecked = status == "Todas"
            chip.setOnCheckedChangeListener { _, isChecked ->
                if (isChecked) viewModel.setStatusFilter(status)
            }
            binding.chipGroupStatus.addView(chip)
        }

        // Chips de filtro por tipo
        viewModel.typeOptions.forEach { type ->
            val chip = layoutInflater.inflate(
                R.layout.item_filter_chip,
                binding.chipGroupType,
                false
            ) as Chip
            chip.text = type
            chip.isChecked = type == "Todas"
            chip.setOnCheckedChangeListener { _, isChecked ->
                if (isChecked) viewModel.setTypeFilter(type)
            }
            binding.chipGroupType.addView(chip)
        }
    }

    private fun observeViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    adapter.submitList(state.tasks)

                    // Mostrar/ocultar empty state
                    if (!state.isLoading) {
                        binding.emptyState.visibility =
                            if (state.tasks.isEmpty()) View.VISIBLE else View.GONE
                        binding.rvTasks.visibility =
                            if (state.tasks.isEmpty()) View.GONE else View.VISIBLE
                    }

                    // Snackbar para mensajes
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
