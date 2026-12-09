
package com.yusvan.sakucerita.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yusvan.sakucerita.data.local.MemoEntity
import com.yusvan.sakucerita.data.repository.MemoRepository
import com.yusvan.sakucerita.utils.PhotoStorage
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MemoViewModel(
    private val repository: MemoRepository
) : ViewModel() {

    val memoList: StateFlow<List<MemoEntity>> = repository.getAllMemo().stateIn
    (
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    fun tambahMemo(
        jenisMemo: String,
        judul: String,
        teks: String,
        fotoPath: String?,
        tanggal: Long
    ) {
        viewModelScope.launch 
        {
            val memo = MemoEntity(
                jenisMemo = jenisMemo,
                judul = judul,
                teks = teks,
                fotoPath = fotoPath,
                tanggal = tanggal
            )
            repository.insertMemo(memo)
        }
    }

    fun updateMemo(memo: MemoEntity) {
        viewModelScope.launch {
            val memoLama = repository.getMemoById(memo.id)
            repository.updateMemo(memo)
            if (memoLama?.fotoPath != memo.fotoPath) 
            {
                PhotoStorage.deleteImage(memoLama?.fotoPath)
            }
        }
    }

    fun hapusMemo(memo: MemoEntity) {
        viewModelScope.launch 
        {
            repository.deleteMemo(memo)
            PhotoStorage.deleteImage(memo.fotoPath)
        }
    }
}
