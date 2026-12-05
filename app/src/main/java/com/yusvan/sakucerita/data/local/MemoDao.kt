package com.yusvan.sakucerita.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface MemoDao {

    @Query("SELECT * FROM memo ORDER BY tanggal DESC")
    fun getAllMemo(): Flow<List<MemoEntity>>

    @Query("SELECT * FROM memo WHERE id = :id")
    suspend fun getMemoById(id: Long): MemoEntity?

    @Insert
    suspend fun insertMemo(memo: MemoEntity)

    @Update
    suspend fun updateMemo(memo: MemoEntity)

    @Delete
    suspend fun deleteMemo(memo: MemoEntity)
}