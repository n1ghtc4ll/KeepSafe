package com.example.cardioproject.anthrodiary.data.local

/*
@Database(entities = [AnthroMeasurementEntity::class], version = 1, exportSchema = false)
abstract class AnthroDiaryDatabase : RoomDatabase() {

    abstract fun anthroMeasurementDao(): AnthroMeasurementDao

    companion object {
        private const val DATABASE_NAME = "anthro_diary.db"

        @Volatile
        private var instance: AnthroDiaryDatabase? = null

        fun getInstance(context: Context): AnthroDiaryDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AnthroDiaryDatabase::class.java,
                    DATABASE_NAME
                ).build().also { instance = it }
            }
    }
}*/
