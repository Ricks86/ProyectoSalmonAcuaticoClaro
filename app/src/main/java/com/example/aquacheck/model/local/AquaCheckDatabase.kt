package com.example.aquacheck.model.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import com.example.aquacheck.model.local.dao.ChecklistAnswerDao
import com.example.aquacheck.model.local.dao.ChecklistRecordDao
import com.example.aquacheck.model.local.dao.ImmersionPlanDao
import com.example.aquacheck.model.local.dao.PostDiveLogDao
import com.example.aquacheck.model.local.dao.SafetyAlertDao
import com.example.aquacheck.model.local.dao.TemplateDao
import com.example.aquacheck.model.local.dao.TemplateItemDao
import com.example.aquacheck.model.local.dao.UserDao
import com.example.aquacheck.model.local.entities.AnswerStatus
import com.example.aquacheck.model.local.entities.ChecklistAnswer
import com.example.aquacheck.model.local.entities.ChecklistRecord
import com.example.aquacheck.model.local.entities.ChecklistType
import com.example.aquacheck.model.local.entities.CriticalEquipmentType
import com.example.aquacheck.model.local.entities.DepthRange
import com.example.aquacheck.model.local.entities.FaenaResult
import com.example.aquacheck.model.local.entities.ImmersionLevel
import com.example.aquacheck.model.local.entities.ImmersionPlan
import com.example.aquacheck.model.local.entities.ImmersionStatus
import com.example.aquacheck.model.local.entities.ImportanceLevel
import com.example.aquacheck.model.local.entities.PostDiveLog
import com.example.aquacheck.model.local.entities.SafetyAlert
import com.example.aquacheck.model.local.entities.Template
import com.example.aquacheck.model.local.entities.TemplateItem
import com.example.aquacheck.model.local.entities.User
import com.example.aquacheck.model.local.entities.UserRole

/**
 * Conversores de tipos para Room.
 *
 * Mapea los enums del modelo de dominio de AquaCheck hacia y desde representaciones String en SQLite.
 */
class AquaCheckConverters {

    @TypeConverter fun fromUserRole(value: UserRole): String = value.name
    @TypeConverter fun toUserRole(value: String): UserRole = UserRole.valueOf(value)

    @TypeConverter fun fromImmersionLevel(value: ImmersionLevel): String = value.name
    @TypeConverter fun toImmersionLevel(value: String): ImmersionLevel = ImmersionLevel.valueOf(value)

    @TypeConverter fun fromImmersionStatus(value: ImmersionStatus): String = value.name
    @TypeConverter fun toImmersionStatus(value: String): ImmersionStatus = ImmersionStatus.valueOf(value)

    @TypeConverter fun fromChecklistType(value: ChecklistType): String = value.name
    @TypeConverter fun toChecklistType(value: String): ChecklistType = ChecklistType.valueOf(value)

    @TypeConverter fun fromAnswerStatus(value: AnswerStatus): String = value.name
    @TypeConverter fun toAnswerStatus(value: String): AnswerStatus = AnswerStatus.valueOf(value)

    @TypeConverter fun fromImportanceLevel(value: ImportanceLevel): String = value.name
    @TypeConverter fun toImportanceLevel(value: String): ImportanceLevel = ImportanceLevel.valueOf(value)

    @TypeConverter fun fromCriticalEquipmentType(value: CriticalEquipmentType): String = value.name
    @TypeConverter fun toCriticalEquipmentType(value: String): CriticalEquipmentType = CriticalEquipmentType.valueOf(value)

    @TypeConverter fun fromDepthRange(value: DepthRange): String = value.name
    @TypeConverter fun toDepthRange(value: String): DepthRange = DepthRange.valueOf(value)

    @TypeConverter fun fromFaenaResult(value: FaenaResult): String = value.name
    @TypeConverter fun toFaenaResult(value: String): FaenaResult = FaenaResult.valueOf(value)
}

/**
 * Base de datos local de AquaCheck construida con Room sobre SQLite.
 *
 * Versión 4: Incorpora bitácoras post-inmersión ([PostDiveLog]) y alertas inborrables de seguridad ([SafetyAlert]).
 */
@Database(
    entities = [
        User::class,
        Template::class,
        TemplateItem::class,
        ImmersionPlan::class,
        ChecklistRecord::class,
        ChecklistAnswer::class,
        PostDiveLog::class,
        SafetyAlert::class
    ],
    version = 6,
    exportSchema = false
)
@TypeConverters(AquaCheckConverters::class)
abstract class AquaCheckDatabase : RoomDatabase() {

    abstract fun userDao(): UserDao
    abstract fun templateDao(): TemplateDao
    abstract fun templateItemDao(): TemplateItemDao
    abstract fun immersionPlanDao(): ImmersionPlanDao
    abstract fun checklistRecordDao(): ChecklistRecordDao
    abstract fun checklistAnswerDao(): ChecklistAnswerDao
    abstract fun postDiveLogDao(): PostDiveLogDao
    abstract fun safetyAlertDao(): SafetyAlertDao

    companion object {
        @Volatile
        private var INSTANCE: AquaCheckDatabase? = null

        fun getInstance(context: Context): AquaCheckDatabase {
            return INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    AquaCheckDatabase::class.java,
                    "aquacheck.db"
                )
                .fallbackToDestructiveMigration(dropAllTables = true)
                .build().also { INSTANCE = it }
            }
        }
    }
}
