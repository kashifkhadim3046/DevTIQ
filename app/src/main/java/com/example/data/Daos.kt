package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface AdminDao {
    @Query("SELECT COUNT(*) FROM admins")
    fun observeAdminCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM admins")
    suspend fun getAdminCount(): Int

    @Query("SELECT * FROM admins WHERE LOWER(email) = LOWER(:email) LIMIT 1")
    suspend fun findByEmail(email: String): AdminEntity?

    @Query("SELECT * FROM admins LIMIT 1")
    fun observePrimaryAdmin(): Flow<AdminEntity?>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(admin: AdminEntity): Long

    @Update
    suspend fun update(admin: AdminEntity)
}

@Dao
interface ApplicantDao {
    @Query("SELECT * FROM applicants ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<ApplicantEntity>>

    @Query("SELECT * FROM applicants WHERE id = :id LIMIT 1")
    fun observeById(id: Long): Flow<ApplicantEntity?>

    @Query("SELECT * FROM applicants WHERE id = :id LIMIT 1")
    suspend fun findById(id: Long): ApplicantEntity?

    @Query("SELECT * FROM applicants WHERE LOWER(email) = LOWER(:email) LIMIT 1")
    suspend fun findByEmail(email: String): ApplicantEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(applicant: ApplicantEntity): Long

    @Update
    suspend fun update(applicant: ApplicantEntity)
}

@Dao
interface InternshipProgramDao {
    @Query("SELECT * FROM internship_programs ORDER BY isActive DESC, createdAt DESC")
    fun observeAll(): Flow<List<InternshipProgramEntity>>

    @Query("SELECT * FROM internship_programs WHERE isActive = 1 ORDER BY createdAt DESC")
    fun observeActive(): Flow<List<InternshipProgramEntity>>

    @Query("SELECT COUNT(*) FROM internship_programs")
    suspend fun count(): Int

    @Query("SELECT * FROM internship_programs WHERE id = :id LIMIT 1")
    suspend fun findById(id: Long): InternshipProgramEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(program: InternshipProgramEntity): Long

    @Update
    suspend fun update(program: InternshipProgramEntity)
}

@Dao
interface InternshipApplicationDao {
    @Query("SELECT * FROM internship_applications ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<InternshipApplicationEntity>>

    @Query("SELECT * FROM internship_applications WHERE applicantId = :applicantId ORDER BY createdAt DESC")
    fun observeForApplicant(applicantId: Long): Flow<List<InternshipApplicationEntity>>

    @Query("SELECT * FROM internship_applications WHERE id = :id LIMIT 1")
    suspend fun findById(id: Long): InternshipApplicationEntity?

    @Query("SELECT * FROM internship_applications WHERE applicantId = :applicantId AND programId = :programId LIMIT 1")
    suspend fun findExisting(applicantId: Long, programId: Long): InternshipApplicationEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(application: InternshipApplicationEntity): Long

    @Update
    suspend fun update(application: InternshipApplicationEntity)
}

@Dao
interface InternshipEnrollmentDao {
    @Query("SELECT * FROM internship_enrollments ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<InternshipEnrollmentEntity>>

    @Query("SELECT * FROM internship_enrollments WHERE applicantId = :applicantId ORDER BY createdAt DESC")
    fun observeForApplicant(applicantId: Long): Flow<List<InternshipEnrollmentEntity>>

    @Query("SELECT * FROM internship_enrollments WHERE applicationId = :applicationId LIMIT 1")
    suspend fun findByApplicationId(applicationId: Long): InternshipEnrollmentEntity?

    @Query("SELECT * FROM internship_enrollments WHERE id = :id LIMIT 1")
    suspend fun findById(id: Long): InternshipEnrollmentEntity?

    @Query("SELECT COUNT(*) FROM internship_enrollments")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(enrollment: InternshipEnrollmentEntity): Long

    @Update
    suspend fun update(enrollment: InternshipEnrollmentEntity)
}

@Dao
interface OfferLetterDao {
    @Query("SELECT * FROM offer_letters ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<OfferLetterEntity>>

    @Query("SELECT * FROM offer_letters WHERE applicantId = :applicantId ORDER BY createdAt DESC")
    fun observeForApplicant(applicantId: Long): Flow<List<OfferLetterEntity>>

    @Query("SELECT * FROM offer_letters WHERE UPPER(offerLetterId) = UPPER(:documentId) LIMIT 1")
    suspend fun findByDocumentId(documentId: String): OfferLetterEntity?

    @Query("SELECT * FROM offer_letters WHERE enrollmentId = :enrollmentId AND status = 'Active' LIMIT 1")
    suspend fun findActiveByEnrollment(enrollmentId: Long): OfferLetterEntity?

    @Query("SELECT COUNT(*) FROM offer_letters")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(offerLetter: OfferLetterEntity): Long

    @Update
    suspend fun update(offerLetter: OfferLetterEntity)
}

@Dao
interface CertificateDao {
    @Query("SELECT * FROM certificates ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<CertificateEntity>>

    @Query("SELECT * FROM certificates WHERE applicantId = :applicantId ORDER BY createdAt DESC")
    fun observeForApplicant(applicantId: Long): Flow<List<CertificateEntity>>

    @Query("SELECT * FROM certificates WHERE UPPER(certificateId) = UPPER(:documentId) LIMIT 1")
    suspend fun findByDocumentId(documentId: String): CertificateEntity?

    @Query("SELECT * FROM certificates WHERE enrollmentId = :enrollmentId AND status = 'Active' LIMIT 1")
    suspend fun findActiveByEnrollment(enrollmentId: Long): CertificateEntity?

    @Query("SELECT COUNT(*) FROM certificates")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(certificate: CertificateEntity): Long

    @Update
    suspend fun update(certificate: CertificateEntity)
}

@Dao
interface VerificationLogDao {
    @Query("SELECT * FROM document_verification_logs ORDER BY verifiedAt DESC LIMIT 100")
    fun observeAll(): Flow<List<DocumentVerificationLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(log: DocumentVerificationLogEntity): Long
}

@Dao
interface NotificationDao {
    @Query("SELECT * FROM notifications WHERE applicantId = :applicantId ORDER BY createdAt DESC")
    fun observeForApplicant(applicantId: Long): Flow<List<NotificationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(notification: NotificationEntity): Long

    @Query("UPDATE notifications SET isRead = 1 WHERE applicantId = :applicantId")
    suspend fun markAllRead(applicantId: Long)
}

@Dao
interface PasswordResetDao {
    @Query("SELECT * FROM password_resets WHERE LOWER(email) = LOWER(:email) AND resetCode = :code AND used = 0 LIMIT 1")
    suspend fun findValidToken(email: String, code: String): PasswordResetEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(reset: PasswordResetEntity): Long

    @Update
    suspend fun update(reset: PasswordResetEntity)
}

@Dao
interface CompanySettingsDao {
    @Query("SELECT * FROM company_settings WHERE id = 1 LIMIT 1")
    fun observeSettings(): Flow<CompanySettingsEntity?>

    @Query("SELECT * FROM company_settings WHERE id = 1 LIMIT 1")
    suspend fun getSettings(): CompanySettingsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(settings: CompanySettingsEntity)
}

@Dao
interface ContactMessageDao {
    @Query("SELECT * FROM contact_messages ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<ContactMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(message: ContactMessageEntity): Long
}
