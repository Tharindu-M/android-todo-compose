package my.single.mapp.data.local.database

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity
data class TodoItem(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val description: String = "",
    val isCompleted: Boolean = false,
) {
    val isActive: Boolean
        get() = !isCompleted

    val titleForList: String
        get() = title.ifBlank { description }

    val isEmpty: Boolean
        get() = title.isBlank() && description.isBlank()
}
