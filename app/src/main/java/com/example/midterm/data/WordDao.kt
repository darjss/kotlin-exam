package com.example.midterm.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface WordDao {
    @Query("SELECT * FROM words ORDER BY id ASC")
    fun getAllWords(): Flow<List<Word>>
    
    @Query("SELECT * FROM words WHERE id = :id")
    fun getWord(id: Int): Flow<Word?>
    
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(word: Word)
    
    @Update
    suspend fun update(word: Word)
    
    @Delete
    suspend fun delete(word: Word)
}
