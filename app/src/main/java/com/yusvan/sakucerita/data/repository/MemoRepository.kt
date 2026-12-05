package com.yusvan.sakucerita.data.repository

import com.yusvan.sakucerita.data.local.MemoDao
import com.yusvan.sakucerita.data.local.MemoEntity
import kotlinx.coroutines.flow.Flow

class MemoRepository(
    private val memoDao: MemoDao
) {

    fun getAllMemo(): Flow<List<MemoEntity>> {
        return memoDao.getAllMemo()
    }

    suspend fun getMemoById(id: Long): MemoEntity? {
        return memoDao.getMemoById(id)
    }

    suspend fun insertMemo(memo: MemoEntity) {
        memoDao.insertMemo(memo)
    }

    suspend fun updateMemo(memo: MemoEntity) {
        memoDao.updateMemo(memo)
    }

    suspend fun deleteMemo(memo: MemoEntity) {
        memoDao.deleteMemo(memo)
    }
}