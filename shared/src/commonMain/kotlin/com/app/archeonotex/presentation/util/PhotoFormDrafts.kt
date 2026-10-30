package com.app.archeonotex.presentation.util

import com.app.archeonotex.domain.photo.PhotoChanges
import com.app.archeonotex.domain.photo.PhotoStorage
import com.app.archeonotex.domain.photo.StoredPhoto
import com.app.archeonotex.presentation.ui.items.PhotoUiItem

class PhotoFormDrafts(private val storage: PhotoStorage) {

    private val added = mutableListOf<StoredPhoto>()
    private val removed = linkedMapOf<String, String?>()

    fun add(photo: StoredPhoto) {
        added += photo
    }

    fun remove(photo: PhotoUiItem) {
        val draft = added.firstOrNull { it.id == photo.id }
        if (draft != null) {
            added -= draft
            storage.discard(listOf(draft.localPath))
        } else {
            removed[photo.id] = photo.localPath
        }
    }

    fun changes(): PhotoChanges = PhotoChanges(added = added.toList(), removedIds = removed.keys.toList())

    fun onSaved() {
        added.clear()
        storage.discard(removed.values.filterNotNull())
        removed.clear()
    }

    fun onDiscarded() {
        storage.discard(added.map { it.localPath })
        added.clear()
        removed.clear()
    }
}