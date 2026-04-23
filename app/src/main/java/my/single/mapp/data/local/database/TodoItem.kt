package my.single.mapp.data.local.database

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Entity
data class TodoItem(
    @PrimaryKey(autoGenerate = true)
    val uid: Int = 0,
    val title: String,
    var isCompleted: Boolean = false,
)

@Dao
interface TodoDao {
    @Query("SELECT * FROM todoitem ORDER BY uid DESC")
    fun getTodos(): Flow<List<TodoItem>>

    @Insert
    suspend fun insertTodo(item: TodoItem)

    @Update
    suspend fun updateTodo(item: TodoItem)

    @Delete
    suspend fun deleteTodo(item: TodoItem)

    @Query("DELETE FROM todoitem WHERE uid = :id")
    suspend fun deleteById(id: Int)
}
