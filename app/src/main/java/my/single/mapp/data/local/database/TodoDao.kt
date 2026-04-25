package my.single.mapp.data.local.database

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface TodoDao {
    @Query("SELECT * FROM todoitem ORDER BY id ASC")
    fun getTodos(): Flow<List<TodoItem>>

    @Query("SELECT * FROM todoitem WHERE id = :id")
    suspend fun getTodoById(id: String): TodoItem?

    @Query("SELECT * FROM todoitem WHERE id = :id")
    fun observeTodoById(id: String): Flow<TodoItem?>

    @Upsert
    suspend fun upsert(item: TodoItem)

    @Upsert
    suspend fun upsertAll(items: List<TodoItem>)

    @Delete
    suspend fun deleteTodo(item: TodoItem)

    @Query("DELETE FROM todoitem WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM todoitem WHERE isCompleted = 1")
    suspend fun deleteCompleted()

    @Query("UPDATE todoitem SET isCompleted = :completed WHERE id = :id")
    suspend fun updateCompleted(id: String, completed: Boolean)

    @Query("DELETE FROM todoitem")
    suspend fun deleteAll()
}
