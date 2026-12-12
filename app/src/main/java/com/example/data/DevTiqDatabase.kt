package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        AdminEntity::class,
        ApplicantEntity::class,
        InternshipProgramEntity::class,
        InternshipApplicationEntity::class,
        InternshipEnrollmentEntity::class,
        OfferLetterEntity::class,
        CertificateEntity::class,
        DocumentVerificationLogEntity::class,
        NotificationEntity::class,
        PasswordResetEntity::class,
        CompanySettingsEntity::class,
        ContactMessageEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class DevTiqDatabase : RoomDatabase() {
    abstract fun adminDao(): AdminDao
    abstract fun applicantDao(): ApplicantDao
    abstract fun programDao(): InternshipProgramDao
    abstract fun applicationDao(): InternshipApplicationDao
    abstract fun enrollmentDao(): InternshipEnrollmentDao
    abstract fun offerLetterDao(): OfferLetterDao
    abstract fun certificateDao(): CertificateDao
    abstract fun verificationLogDao(): VerificationLogDao
    abstract fun notificationDao(): NotificationDao
    abstract fun passwordResetDao(): PasswordResetDao
    abstract fun settingsDao(): CompanySettingsDao
    abstract fun contactMessageDao(): ContactMessageDao

    companion object {
        @Volatile
        private var INSTANCE: DevTiqDatabase? = null

        fun getInstance(context: Context): DevTiqDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    DevTiqDatabase::class.java,
                    "devtiq_platform.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
