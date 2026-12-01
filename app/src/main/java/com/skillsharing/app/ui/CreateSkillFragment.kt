package com.skillsharing.app.ui

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.skillsharing.app.data.FirebaseRepository
import com.skillsharing.app.databinding.FragmentCreateSkillBinding
import com.skillsharing.app.util.ImageCodec
import com.skillsharing.app.util.show
import com.skillsharing.app.util.textValue

class CreateSkillFragment : Fragment() {
    private var _binding: FragmentCreateSkillBinding? = null
    private val binding get() = _binding!!
    private val repository = FirebaseRepository()
    private var selectedPhoto: Uri? = null

    private val photoPicker = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let {
            persistReadPermission(it)
            selectedPhoto = it
            binding.coverPreview.setImageURI(it)
            binding.coverHint.text = "Cover image selected"
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentCreateSkillBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.chooseCoverButton.setOnClickListener { photoPicker.launch(arrayOf("image/*")) }
        binding.postButton.setOnClickListener { postSkill() }
    }

    private fun postSkill() {
        val title = binding.skillTitleInput.textValue()
        val category = binding.categoryInput.textValue()
        val description = binding.descriptionInput.textValue()
        val level = binding.levelBar.rating.toLong()
        listOf(binding.skillTitleInput, binding.categoryInput, binding.descriptionInput).forEach { it.error = null }
        when {
            title.length !in 2..60 -> binding.skillTitleInput.error = "Use 2–60 characters."
            category.length !in 2..30 -> binding.categoryInput.error = "Use 2–30 characters."
            level !in 1L..5L -> binding.levelHint.text = "Choose a level from 1 to 5."
            description.length !in 10..1024 -> binding.descriptionInput.error = "Description must be 10–1024 characters."
            selectedPhoto == null -> binding.message.apply { text = "Choose one cover image first."; show(true) }
            else -> {
                setLoading(true)
                ImageCodec.toSmallDataUri(requireContext(), selectedPhoto!!)
                    .onSuccess { photoData ->
                        repository.addSkill(title, category, level, description, photoData) { result ->
                            if (!isAdded) return@addSkill
                            setLoading(false)
                            result.onSuccess {
                                binding.message.text = "Skill shared!"
                                binding.message.show(true)
                                clearForm()
                                findNavController().popBackStack()
                            }.onFailure { error ->
                                binding.message.text = error.localizedMessage ?: "Could not share your skill."
                                binding.message.show(true)
                            }
                        }
                    }
                    .onFailure { error ->
                        setLoading(false)
                        binding.message.text = error.localizedMessage ?: "Could not prepare this image."
                        binding.message.show(true)
                    }
            }
        }
    }

    private fun clearForm() = with(binding) {
        skillTitleInput.editText?.text?.clear()
        categoryInput.editText?.text?.clear()
        descriptionInput.editText?.text?.clear()
        levelBar.rating = 0f
        selectedPhoto = null
        coverPreview.setImageResource(android.R.drawable.ic_menu_report_image)
        coverHint.text = "One cover image is required"
    }

    private fun setLoading(loading: Boolean) {
        binding.postButton.isEnabled = !loading
        binding.chooseCoverButton.isEnabled = !loading
        binding.progress.show(loading)
        if (loading) binding.message.show(false)
    }

    private fun persistReadPermission(uri: Uri) {
        try {
            requireContext().contentResolver.takePersistableUriPermission(
                uri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
        } catch (_: SecurityException) {
            // Some providers do not support persistence; the immediate read permission still works.
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
