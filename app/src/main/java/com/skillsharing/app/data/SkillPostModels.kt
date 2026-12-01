package com.skillsharing.app.data

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentSnapshot

data class UserProfile(
    val uid: String,
    val username: String,
    val usernameLowercase: String,
    val email: String
)

data class SkillPost(
    val id: String = "",
    val uid: String = "",
    val username: String = "",
    val skillTitle: String = "",
    val skillTitleLowercase: String = "",
    val category: String = "",
    val categoryLowercase: String = "",
    val level: Long = 0L,
    val description: String = "",
    val coverImageBase64: String = "",
    val createdAt: Timestamp? = null
) {
    companion object {
        fun fromDocument(document: DocumentSnapshot): SkillPost? {
            val uid = document.getString("uid") ?: return null
            return SkillPost(
                id = document.id,
                uid = uid,
                username = document.getString("username") ?: "learner",
                skillTitle = document.getString("skillTitle") ?: "",
                skillTitleLowercase = document.getString("skillTitleLowercase") ?: "",
                category = document.getString("category") ?: "",
                categoryLowercase = document.getString("categoryLowercase") ?: "",
                level = document.getLong("level") ?: 0L,
                description = document.getString("description") ?: "",
                coverImageBase64 = document.getString("coverImageBase64") ?: "",
                createdAt = document.getTimestamp("createdAt")
            )
        }
    }
}
