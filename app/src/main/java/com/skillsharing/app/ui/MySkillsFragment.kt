package com.skillsharing.app.ui

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.ListenerRegistration
import com.skillsharing.app.data.FirebaseRepository
import com.skillsharing.app.data.SkillPost
import com.skillsharing.app.databinding.FragmentMySkillsBinding
import com.skillsharing.app.util.ImageCodec
import com.skillsharing.app.util.show
import com.skillsharing.app.util.textValue

/** Editing happens in the top panel of this page, never on a separate screen. */
class MySkillsFragment : Fragment() {
    private var _binding: FragmentMySkillsBinding? = null
    private val binding get() = _binding!!
    private val repository = FirebaseRepository()
    private val adapter = SkillAdapter(::openEditor)
    private var listener: ListenerRegistration? = null
    private var editingSkill: SkillPost? = null
    private var replacementPhoto: Uri? = null

    private val imagePicker = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let {
            persistReadPermission(it)
            replacementPhoto = it
            binding.editCoverPreview.setImageURI(it)
            binding.editCoverHint.text = "New cover image selected"
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentMySkillsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.skillsList.layoutManager = LinearLayoutManager(requireContext())
        binding.skillsList.adapter = adapter
        binding.changeCoverButton.setOnClickListener { imagePicker.launch(arrayOf("image/*")) }
        binding.saveButton.setOnClickListener { saveChanges() }
        binding.deleteButton.setOnClickListener { confirmDelete() }
        binding.cancelEditButton.setOnClickListener { closeEditor() }
        startListening()
    }

    private fun startListening() {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
        listener?.remove()
        binding.progress.show(true)
        listener = repository.listenToMySkills(uid,
            onChanged = { skills ->
                if (!isAdded) return@listenToMySkills
                binding.progress.show(false)
                adapter.submitList(skills)
                binding.emptyMessage.show(skills.isEmpty())
            },
            onError = { error ->
                if (!isAdded) return@listenToMySkills
                binding.progress.show(false)
                binding.errorMessage.text = error.localizedMessage ?: "Could not load your skills."
                binding.errorMessage.show(true)
            }
        )
    }

    private fun openEditor(skill: SkillPost) = with(binding) {
        editingSkill = skill
        replacementPhoto = null
        editPanel.show(true)
        editSkillTitleInput.editText?.setText(skill.skillTitle)
        editCategoryInput.editText?.setText(skill.category)
        editDescriptionInput.editText?.setText(skill.description)
        editLevelBar.rating = skill.level.toFloat()
        ImageCodec.loadDataUri(editCoverPreview, skill.coverImageBase64)
        editCoverHint.text = "Keep current cover image or choose a replacement"
        editPanel.requestFocus()
        scrollContainer.smoothScrollTo(0, 0)
    }

    private fun saveChanges() {
        val skill = editingSkill ?: return
        val title = binding.editSkillTitleInput.textValue()
        val category = binding.editCategoryInput.textValue()
        val description = binding.editDescriptionInput.textValue()
        val level = binding.editLevelBar.rating.toLong()
        listOf(binding.editSkillTitleInput, binding.editCategoryInput, binding.editDescriptionInput).forEach { it.error = null }
        when {
            title.length !in 2..60 -> binding.editSkillTitleInput.error = "Use 2–60 characters."
            category.length !in 2..30 -> binding.editCategoryInput.error = "Use 2–30 characters."
            level !in 1L..5L -> binding.editLevelHint.text = "Choose a level from 1 to 5."
            description.length !in 10..1024 -> binding.editDescriptionInput.error = "Skill description must be 10–1024 characters."
            else -> {
                setLoading(true)
                val imageResult = replacementPhoto?.let { ImageCodec.toSmallDataUri(requireContext(), it) }
                    ?: Result.success(skill.coverImageBase64)
                imageResult.onSuccess { image ->
                    repository.updateSkill(skill, title, category, level, description, image) { result ->
                        if (!isAdded) return@updateSkill
                        setLoading(false)
                        result.onSuccess { closeEditor() }
                            .onFailure { showEditError(it.localizedMessage ?: "Could not save your changes.") }
                    }
                }.onFailure {
                    setLoading(false)
                    showEditError(it.localizedMessage ?: "Could not prepare this image.")
                }
            }
        }
    }

    private fun confirmDelete() {
        val skill = editingSkill ?: return
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Delete skill?")
            .setMessage("This will permanently remove this skill and its description.")
            .setNegativeButton(android.R.string.cancel, null)
            .setPositiveButton("Delete") { _, _ ->
                setLoading(true)
                repository.deleteSkill(skill.id) { result ->
                    if (!isAdded) return@deleteSkill
                    setLoading(false)
                    result.onSuccess { closeEditor() }
                        .onFailure { showEditError(it.localizedMessage ?: "Could not delete this skill.") }
                }
            }.show()
    }

    private fun showEditError(message: String) {
        binding.editMessage.text = message
        binding.editMessage.show(true)
    }

    private fun closeEditor() = with(binding) {
        editingSkill = null
        replacementPhoto = null
        editPanel.show(false)
        editMessage.show(false)
    }

    private fun setLoading(loading: Boolean) {
        binding.saveButton.isEnabled = !loading
        binding.deleteButton.isEnabled = !loading
        binding.changeCoverButton.isEnabled = !loading
        binding.progress.show(loading)
        if (loading) binding.editMessage.show(false)
    }

    override fun onStop() {
        listener?.remove()
        listener = null
        super.onStop()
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
