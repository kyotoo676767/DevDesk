package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.model.CommandEntity
import com.example.data.model.DashboardWorkflowStepEntity
import com.example.data.model.NoteEntity
import com.example.data.model.ProjectEntity
import com.example.data.model.SnippetEntity
import com.example.data.model.TaskEntity
import com.example.data.model.WorkflowEntity
import com.example.data.model.WorkflowStepEntity

@Database(
    entities = [
        ProjectEntity::class,
        TaskEntity::class,
        NoteEntity::class,
        SnippetEntity::class,
        CommandEntity::class,
        WorkflowEntity::class,
        WorkflowStepEntity::class,
        DashboardWorkflowStepEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class DevDeskDatabase : RoomDatabase() {
    abstract fun devDeskDao(): DevDeskDao

    companion object {
        @Volatile
        private var INSTANCE: DevDeskDatabase? = null

        fun getInstance(context: Context): DevDeskDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    DevDeskDatabase::class.java,
                    "devdesk_workspace.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
