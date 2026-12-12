package com.example.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "admins",
    indices = [Index(value = ["email"], unique = true)]
)
data class AdminEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val fullName: String,
    val email: String,
    val passwordHash: String,
    val role: String = "FOUNDER",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "applicants",
    indices = [Index(value = ["email"], unique = true)]
)
data class ApplicantEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val fullName: String,
    val email: String,
    val mobileNumber: String,
    val passwordHash: String,
    val country: String,
    val university: String,
    val educationLevel: String,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "internship_programs",
    indices = [Index(value = ["code"], unique = true)]
)
data class InternshipProgramEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val code: String,
    val title: String,
    val department: String,
    val duration: String,
    val locationMode: String,
    val description: String,
    val skillsRequired: String,
    val stipendInfo: String,
    val applicationDeadline: String,
    val startDate: String,
    val endDate: String,
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "internship_applications",
    foreignKeys = [
        ForeignKey(
            entity = ApplicantEntity::class,
            parentColumns = ["id"],
            childColumns = ["applicantId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = InternshipProgramEntity::class,
            parentColumns = ["id"],
            childColumns = ["programId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("applicantId"), Index("programId")]
)
data class InternshipApplicationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val applicantId: Long,
    val programId: Long,
    val fullName: String,
    val email: String,
    val phone: String,
    val country: String,
    val university: String,
    val educationLevel: String,
    val programTitle: String,
    val skills: String,
    val motivation: String,
    val resumeFileName: String,
    val resumeUri: String,
    val status: String = ApplicationStatus.SUBMITTED,
    val adminNotes: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "internship_enrollments",
    foreignKeys = [
        ForeignKey(
            entity = ApplicantEntity::class,
            parentColumns = ["id"],
            childColumns = ["applicantId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = InternshipProgramEntity::class,
            parentColumns = ["id"],
            childColumns = ["programId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = InternshipApplicationEntity::class,
            parentColumns = ["id"],
            childColumns = ["applicationId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("applicantId"), Index("programId"), Index("applicationId"), Index(value = ["internshipCode"], unique = true)]
)
data class InternshipEnrollmentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val applicantId: Long,
    val programId: Long,
    val applicationId: Long,
    val internshipCode: String,
    val studentName: String,
    val position: String,
    val department: String,
    val duration: String,
    val startDate: String,
    val endDate: String,
    val completionDate: String = "",
    val completionStatus: String = EnrollmentStatus.ACTIVE,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "offer_letters",
    foreignKeys = [
        ForeignKey(
            entity = ApplicantEntity::class,
            parentColumns = ["id"],
            childColumns = ["applicantId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = InternshipEnrollmentEntity::class,
            parentColumns = ["id"],
            childColumns = ["enrollmentId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["offerLetterId"], unique = true),
        Index("applicantId"),
        Index("enrollmentId")
    ]
)
data class OfferLetterEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val offerLetterId: String,
    val applicantId: Long,
    val enrollmentId: Long,
    val internshipCode: String,
    val studentName: String,
    val position: String,
    val department: String,
    val duration: String,
    val startDate: String,
    val endDate: String,
    val issueDate: String,
    val authorizedSignature: String,
    val verificationUrl: String,
    val status: String = DocumentStatus.ACTIVE,
    val revokedReason: String = "",
    val reissuedFromId: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "certificates",
    foreignKeys = [
        ForeignKey(
            entity = ApplicantEntity::class,
            parentColumns = ["id"],
            childColumns = ["applicantId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = InternshipEnrollmentEntity::class,
            parentColumns = ["id"],
            childColumns = ["enrollmentId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["certificateId"], unique = true),
        Index("applicantId"),
        Index("enrollmentId")
    ]
)
data class CertificateEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val certificateId: String,
    val applicantId: Long,
    val enrollmentId: Long,
    val studentName: String,
    val position: String,
    val department: String,
    val duration: String,
    val startDate: String,
    val completionDate: String,
    val issueDate: String,
    val authorizedSignature: String,
    val verificationUrl: String,
    val status: String = DocumentStatus.ACTIVE,
    val revokedReason: String = "",
    val reissuedFromId: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "document_verification_logs",
    indices = [Index("documentId")]
)
data class DocumentVerificationLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val documentId: String,
    val documentType: String,
    val resultStatus: String,
    val sourceChannel: String = "PUBLIC_VERIFIER",
    val verifiedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "notifications",
    foreignKeys = [
        ForeignKey(
            entity = ApplicantEntity::class,
            parentColumns = ["id"],
            childColumns = ["applicantId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("applicantId")]
)
data class NotificationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val applicantId: Long,
    val title: String,
    val message: String,
    val isRead: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "password_resets",
    indices = [Index("email"), Index(value = ["resetCode"], unique = true)]
)
data class PasswordResetEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val email: String,
    val resetCode: String,
    val expiresAt: Long,
    val used: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "company_settings")
data class CompanySettingsEntity(
    @PrimaryKey val id: Int = 1,
    val companyName: String = "DevTIQ",
    val tagline: String = "Develop Intelligence. Automate Tomorrow.",
    val companyEmail: String = "contact@devtiq.com",
    val founderName: String = "DevTIQ Founder",
    val authorizedSignature: String = "Founder & CEO, DevTIQ",
    val verificationBaseUrl: String = "https://devtiq.com/verify.php",
    val offerPrefix: String = "DTIQ-OFFER",
    val certificatePrefix: String = "DTIQ-CERT",
    val smtpHost: String = "",
    val smtpPort: String = "587",
    val smtpConfigured: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "contact_messages")
data class ContactMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val fullName: String,
    val email: String,
    val subject: String,
    val division: String,
    val message: String,
    val createdAt: Long = System.currentTimeMillis()
)

object ApplicationStatus {
    const val SUBMITTED = "Submitted"
    const val UNDER_REVIEW = "Under Review"
    const val SHORTLISTED = "Shortlisted"
    const val SELECTED = "Selected"
    const val REJECTED = "Rejected"

    val all = listOf(SUBMITTED, UNDER_REVIEW, SHORTLISTED, SELECTED, REJECTED)
}

object EnrollmentStatus {
    const val ACTIVE = "Active"
    const val COMPLETED = "Completed"
    const val WITHDRAWN = "Withdrawn"
}

object DocumentStatus {
    const val ACTIVE = "Active"
    const val REVOKED = "Revoked"
}
