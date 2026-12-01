package com.skillsharing.app.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.recyclerview.widget.RecyclerView
import com.skillsharing.app.R
import com.skillsharing.app.data.SkillPost
import com.skillsharing.app.databinding.ItemSkillBinding
import com.skillsharing.app.util.ImageCodec
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class SkillAdapter(private val onEditClick: ((SkillPost) -> Unit)? = null) :
    RecyclerView.Adapter<SkillAdapter.SkillViewHolder>() {

    private val items = mutableListOf<SkillPost>()

    fun submitList(newItems: List<SkillPost>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SkillViewHolder {
        val binding = ItemSkillBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return SkillViewHolder(binding)
    }

    override fun onBindViewHolder(holder: SkillViewHolder, position: Int) = holder.bind(items[position])
    override fun getItemCount(): Int = items.size

    inner class SkillViewHolder(private val binding: ItemSkillBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(post: SkillPost) = with(binding) {
            skillTitle.text = post.skillTitle
            category.text = root.context.getString(R.string.category_format, post.category)
            level.text = root.context.getString(R.string.level_format, post.level)
            usernameAndDate.text = root.context.getString(
                R.string.by_user_on_date,
                post.username,
                post.createdAt?.toDate()?.let(::formatDate) ?: root.context.getString(R.string.just_now)
            )
            description.text = post.description
            if (post.coverImageBase64.isNotBlank()) ImageCodec.loadDataUri(coverImage, post.coverImageBase64)
            else coverImage.setImageResource(android.R.drawable.ic_menu_report_image)
            editButton.isVisible = onEditClick != null
            editButton.setOnClickListener { onEditClick?.invoke(post) }
        }
    }

    private fun formatDate(date: Date): String =
        SimpleDateFormat("dd MMM yyyy, h:mm a", Locale.getDefault()).format(date)
}
