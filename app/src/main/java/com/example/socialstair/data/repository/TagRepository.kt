package com.example.socialstair.data.repository

import com.example.socialstair.data.model.TagData
import com.example.socialstair.data.model.toMap
import com.google.firebase.firestore.FirebaseFirestore

class TagRepository {

    private val db = FirebaseFirestore.getInstance()

    fun saveTag(
        tagData: TagData,
        onSuccess: () -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        db.collection("tags")
            .add(tagData.toMap())
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { e -> onFailure(e) }
    }
}
