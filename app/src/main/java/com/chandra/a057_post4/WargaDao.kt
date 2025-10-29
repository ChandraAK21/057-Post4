package com.chandra.a057_post4

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update

@Dao
interface WargaDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    fun insert(warga: Warga)

    @Query("SELECT * FROM warga ORDER BY id DESC")
    fun getAllWarga(): LiveData<List<Warga>>

    @Query("SELECT * FROM warga WHERE id = :wargaId LIMIT 1")
    fun getWargaById(wargaId: Int): Warga?

    @Update
    fun update(warga: Warga)
    @Delete
    fun delete(warga: Warga)
    @Query("DELETE FROM warga")
    fun deleteAll()
}