package com.taskmanager.ui.taskform

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.google.android.material.snackbar.Snackbar
import com.taskmanager.R
import com.taskmanager.databinding.FragmentTaskFormBinding
import com.taskmanager.util.DateUtils
import kotlinx.coroutines.launch
import java.util.Calendar

/**
 * Fragment para crear y editar tareas.
 * Modo creación: se abre desde el FAB.
 * Modo edición: se abre desde detalle con un taskId existente.
 */
class TaskFormFragment : Fragment() {

    private var _binding: FragmentTaskFormBinding? = null
    private val binding get() = _binding!!

    private val args: TaskFormFragmentArgs by navArgs()
    private val viewModel: TaskFormViewModel by viewModels {
        TaskFormViewModel.Factory(
            if (args.taskId > 0) args.taskId else null
        )
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTaskFormBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupDropdowns()
        setupDatePicker()
        setupListeners()
        observeViewModel()
    }

    private fun setupDropdowns() {
        // Tipo
        val typeAdapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_dropdown_item_1line,
            viewModel.typeOptions
        )
        binding.actType.setAdapter(typeAdapter)

        // Prioridad
        val priorityAdapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_dropdown_item_1line,
            viewModel.priorityOptions
        )
        binding.actPriority.setAdapter(priorityAdapter)

        // Estado
        val statusAdapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_dropdown_item_1line,
            viewModel.statusOptions
        )
        binding.actStatus.setAdapter(statusAdapter)
    }

    private fun setupDatePicker() {
        binding.etDueDate.setOnClickListener { showDatePicker() }
        binding.etDueDate.keyListener = null // Evitar teclado
    }

    private fun showDatePicker() {
        val calendar = Calendar.getInstance()
        val currentDueDate = viewModel.uiState.value.dueDate
        if (currentDueDate > 0) {
            calendar.timeInMillis = currentDueDate
        }

        DatePickerDialog(
            requireContext(),
            { _, year, month, dayOfMonth ->
                val selected = Calendar.getInstance().apply {
                    set(Calendar.YEAR, year)
                    set(Calendar.MONTH, month)
                    set(Calendar.DAY_OF_MONTH, dayOfMonth)
                    set(Calendar.HOUR_OF_DAY, 0)
                    set(Calendar.MINUTE, 0)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }
                viewModel.updateDueDate(selected.timeInMillis)
                binding.etDueDate.setText(DateUtils.formatDate(selected.timeInMillis))
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    private fun setupListeners() {
        // Campos de texto
        binding.etTitle.setOnTextChanged { text ->
            viewModel.updateTitle(text ?: "")
        }

        binding.etDescription.setOnTextChanged { text ->
            viewModel.updateDescription(text ?: "")
        }

        // Dropdowns
        binding.actType.setOnItemClickListener { _, _, position, _ ->
            viewModel.updateType(viewModel.typeOptions[position])
        }

        binding.actPriority.setOnItemClickListener { _, _, position, _ ->
            viewModel.updatePriority(viewModel.priorityOptions[position])
        }

        binding.actStatus.setOnItemClickListener { _, _, position, _ ->
            viewModel.updateStatus(viewModel.statusOptions[position])
        }

        // Botón guardar
        binding.btnSave.setOnClickListener {
            viewModel.saveTask()
        }
    }

    private fun observeViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    // Actualizar UI desde el estado
                    if (!state.isEditMode) {
                        // Precargar valores por defecto en los dropdowns
                        binding.actType.setText(state.type, false)
                        binding.actPriority.setText(state.priority, false)
                        binding.actStatus.setText(state.status, false)

                        if (state.dueDate > 0) {
                            binding.etDueDate.setText(DateUtils.formatDate(state.dueDate))
                        }
                    } else {
                        binding.etTitle.setText(state.title)
                        binding.etDescription.setText(state.description)
                        binding.actType.setText(state.type, false)
                        binding.actPriority.setText(state.priority, false)
                        binding.actStatus.setText(state.status, false)
                        if (state.dueDate > 0) {
                            binding.etDueDate.setText(DateUtils.formatDate(state.dueDate))
                        }
                    }

                    // Título de la pantalla
                    binding.tilTitle.error = state.titleError

                    // Navegar atrás si se guardó
                    if (state.isSaved) {
                        Snackbar.make(binding.root, state.message ?: "", Snackbar.LENGTH_SHORT)
                            .addCallback(object : Snackbar.Callback() {
                                override fun onDismissed(transientBottomBar: Snackbar?, event: Int) {
                                    findNavController().navigateUp()
                                }
                            })
                            .show()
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

/**
 * Extension function para simplificar TextWatcher en EditText.
 */
private fun com.google.android.material.textfield.TextInputLayout.setOnTextChanged(
    onTextChanged: (String?) -> Unit
) {
    editText?.addTextChangedListener(object : android.text.TextWatcher {
        override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
        override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        override fun afterTextChanged(s: android.text.Editable?) {
            onTextChanged(s?.toString())
        }
    })
}
