package com.yusvan.sakucerita.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "memo")
data class MemoEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val jenisMemo: String,
    val judul: String,
    val teks: String,
    val fotoPath: String? = null,
    val tanggal: Long
)