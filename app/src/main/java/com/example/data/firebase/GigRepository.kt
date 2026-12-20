package com.example.data.firebase

import android.content.Context
import com.example.R
import com.example.data.model.BillCategory
import com.example.data.model.DefaultPlatforms
import com.example.data.model.EmiBill
import com.example.data.model.ExpenseCategory
import com.example.data.model.ExpenseEntry
import com.example.data.model.IncomeEntry
import com.example.data.model.LeaveEntry
import com.example.data.model.LeaveType
import com.example.data.model.PayoutEntry
import com.example.data.model.PayoutStatus
import com.example.data.model.ReferralEntry
import com.example.data.model.ReferralStatus
import com.example.data.model.SavingsGoal
import com.example.data.model.UserProfile
import com.example.data.model.VehicleType
import com.example.data.model.WorkShift
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.PersistentCacheSettings
import com.google.firebase.firestore.firestoreSettings
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import org.json.JSONObject
import java.security.MessageDigest

class GigRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        createConfiguredFirestore(context)
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    private fun <T> handleStreamError(error: Throwable, op: OperationType, path: String, uid: String): Nothing {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(exceptionToLog, op, path)
        }
        throw error
    }

    fun observeProfile(userId: String): Flow<UserProfile?> = flow {
        val uid = userId.takeIf { it.isNotBlank() } ?: requireUserId()
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else null
                }
                .catch { error -> handleStreamError<UserProfile?>(error, OperationType.GET, path, uid) }
        )
    }

    fun observeIncomes(userId: String): Flow<List<IncomeEntry>> = flow {
        val uid = userId.takeIf { it.isNotBlank() } ?: requireUserId()
        val path = "users/$uid/incomes"
        emitAll(
            db.collection("users").document(uid).collection("incomes")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(IncomeEntry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.dateMillis }
                }
                .catch { error -> handleStreamError<List<IncomeEntry>>(error, OperationType.LIST, path, uid) }
        )
    }

    fun observeExpenses(userId: String): Flow<List<ExpenseEntry>> = flow {
        val uid = userId.takeIf { it.isNotBlank() } ?: requireUserId()
        val path = "users/$uid/expenses"
        emitAll(
            db.collection("users").document(uid).collection("expenses")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(ExpenseEntry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.dateMillis }
                }
                .catch { error -> handleStreamError<List<ExpenseEntry>>(error, OperationType.LIST, path, uid) }
        )
    }

    fun observePayouts(userId: String): Flow<List<PayoutEntry>> = flow {
        val uid = userId.takeIf { it.isNotBlank() } ?: requireUserId()
        val path = "users/$uid/payouts"
        emitAll(
            db.collection("users").document(uid).collection("payouts")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(PayoutEntry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.expectedDateMillis }
                }
                .catch { error -> handleStreamError<List<PayoutEntry>>(error, OperationType.LIST, path, uid) }
        )
    }

    fun observeShifts(userId: String): Flow<List<WorkShift>> = flow {
        val uid = userId.takeIf { it.isNotBlank() } ?: requireUserId()
        val path = "users/$uid/shifts"
        emitAll(
            db.collection("users").document(uid).collection("shifts")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(WorkShift::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.startTimeMillis }
                }
                .catch { error -> handleStreamError<List<WorkShift>>(error, OperationType.LIST, path, uid) }
        )
    }

    fun observeSavingsGoals(userId: String): Flow<List<SavingsGoal>> = flow {
        val uid = userId.takeIf { it.isNotBlank() } ?: requireUserId()
        val path = "users/$uid/savingsGoals"
        emitAll(
            db.collection("users").document(uid).collection("savingsGoals")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(SavingsGoal::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error -> handleStreamError<List<SavingsGoal>>(error, OperationType.LIST, path, uid) }
        )
    }

    fun observeBills(userId: String): Flow<List<EmiBill>> = flow {
        val uid = userId.takeIf { it.isNotBlank() } ?: requireUserId()
        val path = "users/$uid/bills"
        emitAll(
            db.collection("users").document(uid).collection("bills")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(EmiBill::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.dueDateMillis }
                }
                .catch { error -> handleStreamError<List<EmiBill>>(error, OperationType.LIST, path, uid) }
        )
    }

    fun observeLeaves(userId: String): Flow<List<LeaveEntry>> = flow {
        val uid = userId.takeIf { it.isNotBlank() } ?: requireUserId()
        val path = "users/$uid/leaves"
        emitAll(
            db.collection("users").document(uid).collection("leaves")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(LeaveEntry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.dateMillis }
                }
                .catch { error -> handleStreamError<List<LeaveEntry>>(error, OperationType.LIST, path, uid) }
        )
    }

    fun observeReferrals(userId: String): Flow<List<ReferralEntry>> = flow {
        val uid = userId.takeIf { it.isNotBlank() } ?: requireUserId()
        val path = "users/$uid/referrals"
        emitAll(
            db.collection("users").document(uid).collection("referrals")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(ReferralEntry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.invitedAtMillis }
                }
                .catch { error -> handleStreamError<List<ReferralEntry>>(error, OperationType.LIST, path, uid) }
        )
    }

    suspend fun ensureProfileExists(defaultDarkMode: Boolean, defaultLanguageCode: String = "en"): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val user = auth.currentUser
            val docRef = db.collection("users").document(uid)
            docPath = docRef.path
            val snapshot = docRef.get().await()
            val generatedRiderId = generateUniqueRiderId(uid)
            val generatedReferral = generateReferralCode(uid)

            if (!snapshot.exists()) {
                val name = user?.displayName?.takeIf { it.isNotBlank() }?.take(80) ?: "Delivery Partner"
                val email = user?.email?.take(120)
                val payload = mapOf<String, Any?>(
                    "userId" to uid,
                    "displayName" to name,
                    "email" to email,
                    "mobileNumber" to "",
                    "city" to "",
                    "languageCode" to defaultLanguageCode.take(10),
                    "uniqueRiderId" to generatedRiderId,
                    "referralCode" to generatedReferral,
                    "customDailyHoursGoal" to 8.0,
                    "onboardingCompleted" to false,
                    "vehicleType" to VehicleType.NONE.name,
                    "vehicleName" to "",
                    "odometerKm" to 0.0,
                    "activePlatforms" to DefaultPlatforms.ALL,
                    "darkMode" to defaultDarkMode,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.set(payload).await()
            } else {
                // Backfill uniqueRiderId / referralCode / onboardingCompleted for existing legacy profiles
                val existing = snapshot.toObject(UserProfile::class.java)
                val patch = mutableMapOf<String, Any>()
                if (existing?.uniqueRiderId.isNullOrBlank()) patch["uniqueRiderId"] = generatedRiderId
                if (existing?.referralCode.isNullOrBlank()) patch["referralCode"] = generatedReferral
                if (snapshot.getBoolean("onboardingCompleted") == null && existing?.vehicleEnum() != VehicleType.NONE) {
                    patch["onboardingCompleted"] = true
                }
                if (patch.isNotEmpty()) {
                    patch["updatedAt"] = FieldValue.serverTimestamp()
                    docRef.update(patch).await()
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateProfile(
        displayName: String? = null,
        mobileNumber: String? = null,
        city: String? = null,
        photoUri: String? = null,
        clearPhotoUri: Boolean = false,
        vehicleType: VehicleType? = null,
        vehicleName: String? = null,
        odometerKm: Double? = null,
        activePlatforms: List<String>? = null,
        darkMode: Boolean? = null,
        languageCode: String? = null,
        referredByCode: String? = null,
        customDailyHoursGoal: Double? = null,
        onboardingCompleted: Boolean? = null
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
            docPath = docRef.path
            val updates = mutableMapOf<String, Any>("updatedAt" to FieldValue.serverTimestamp())
            displayName?.let {
                require(it.trim().length in 1..80) { "Name must be 1 to 80 characters" }
                updates["displayName"] = it.trim()
            }
            mobileNumber?.let { updates["mobileNumber"] = it.trim().take(20) }
            city?.let { updates["city"] = it.trim().take(60) }
            if (clearPhotoUri) {
                updates["photoUri"] = FieldValue.delete()
            } else {
                photoUri?.takeIf { it.isNotBlank() }?.let { updates["photoUri"] = it.take(500) }
            }
            vehicleType?.let { updates["vehicleType"] = it.name }
            vehicleName?.let { updates["vehicleName"] = it.trim().take(60) }
            odometerKm?.let { updates["odometerKm"] = it.coerceIn(0.0, 1_000_000.0) }
            activePlatforms?.let { list ->
                updates["activePlatforms"] = list.map { p -> p.trim().take(40) }.filter { p -> p.isNotEmpty() }.take(15)
            }
            darkMode?.let { updates["darkMode"] = it }
            languageCode?.let { updates["languageCode"] = it.trim().take(10).ifEmpty { "en" } }
            referredByCode?.takeIf { it.isNotBlank() }?.let { updates["referredByCode"] = it.trim().uppercase().take(32) }
            customDailyHoursGoal?.let { updates["customDailyHoursGoal"] = it.coerceIn(0.5, 24.0) }
            onboardingCompleted?.let { updates["onboardingCompleted"] = it }
            docRef.update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun setActiveShiftStart(startMillis: Long?): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
            docPath = docRef.path
            val updates = mapOf<String, Any>(
                "activeShiftStartMillis" to (startMillis ?: FieldValue.delete()),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun saveIncome(entry: IncomeEntry): Result<Unit> {
        val isNew = entry.id.isBlank()
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/incomes"
        return try {
            val uid = requireUserId()
            val platform = entry.platform.trim().take(40).ifEmpty { "Other" }
            val base = entry.baseAmount.coerceIn(0.0, 1_000_000.0)
            val incentive = entry.incentiveAmount.coerceIn(0.0, 1_000_000.0)
            val tip = entry.tipAmount.coerceIn(0.0, 1_000_000.0)
            val bonus = entry.bonusAmount.coerceIn(0.0, 1_000_000.0)
            val total = (base + incentive + tip + bonus).coerceIn(0.0, 4_000_000.0)
            val dist = entry.distanceKm.coerceIn(0.0, 10_000.0)
            val orders = entry.ordersCount.coerceIn(0L, 5000L)
            val dateMs = entry.dateMillis.coerceAtLeast(1L)
            val notes = entry.notes.trim().take(200)

            val colRef = db.collection("users").document(uid).collection("incomes")
            val docRef = if (isNew) colRef.document() else colRef.document(entry.id)
            docPath = docRef.path

            if (isNew) {
                val payload = mapOf<String, Any?>(
                    "userId" to uid,
                    "platform" to platform,
                    "baseAmount" to base,
                    "incentiveAmount" to incentive,
                    "tipAmount" to tip,
                    "bonusAmount" to bonus,
                    "totalAmount" to total,
                    "distanceKm" to dist,
                    "ordersCount" to orders,
                    "dateMillis" to dateMs,
                    "notes" to notes,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.set(payload).await()
            } else {
                docRef.update(
                    mapOf(
                        "platform" to platform,
                        "baseAmount" to base,
                        "incentiveAmount" to incentive,
                        "tipAmount" to tip,
                        "bonusAmount" to bonus,
                        "totalAmount" to total,
                        "distanceKm" to dist,
                        "ordersCount" to orders,
                        "dateMillis" to dateMs,
                        "notes" to notes,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (isNew) OperationType.CREATE else OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun saveExpense(entry: ExpenseEntry): Result<Unit> {
        val isNew = entry.id.isBlank()
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/expenses"
        return try {
            val uid = requireUserId()
            val cat = ExpenseCategory.fromRaw(entry.category).name
            val amount = entry.amount.coerceIn(0.0, 1_000_000.0)
            val price = entry.petrolPricePerLitre?.coerceIn(0.0, 1000.0)
            val litres = entry.petrolLitres?.coerceIn(0.0, 500.0)
            val tripKm = entry.tripKm?.coerceIn(0.0, 10_000.0)
            val dateMs = entry.dateMillis.coerceAtLeast(1L)
            val notes = entry.notes.trim().take(200)

            val colRef = db.collection("users").document(uid).collection("expenses")
            val docRef = if (isNew) colRef.document() else colRef.document(entry.id)
            docPath = docRef.path

            if (isNew) {
                val payload = mapOf<String, Any?>(
                    "userId" to uid,
                    "category" to cat,
                    "amount" to amount,
                    "petrolPricePerLitre" to price,
                    "petrolLitres" to litres,
                    "tripKm" to tripKm,
                    "paid" to entry.paid,
                    "dateMillis" to dateMs,
                    "notes" to notes,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.set(payload).await()
            } else {
                val updates = mutableMapOf<String, Any>(
                    "category" to cat,
                    "amount" to amount,
                    "paid" to entry.paid,
                    "dateMillis" to dateMs,
                    "notes" to notes,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                updates["petrolPricePerLitre"] = price ?: FieldValue.delete()
                updates["petrolLitres"] = litres ?: FieldValue.delete()
                updates["tripKm"] = tripKm ?: FieldValue.delete()
                docRef.update(updates).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (isNew) OperationType.CREATE else OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun savePayout(entry: PayoutEntry): Result<Unit> {
        val isNew = entry.id.isBlank()
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/payouts"
        return try {
            val uid = requireUserId()
            val platform = entry.platform.trim().take(40).ifEmpty { "Other" }
            val gross = (entry.grossAmount ?: entry.amount).coerceIn(0.0, 1_000_000.0)
            val ded = (entry.deductionAmount ?: 0.0).coerceIn(0.0, 1_000_000.0)
            val pen = (entry.penaltyAmount ?: 0.0).coerceIn(0.0, 1_000_000.0)
            val adj = (entry.adjustmentAmount ?: 0.0).coerceIn(-1_000_000.0, 1_000_000.0)
            val netAmount = (gross - ded - pen + adj).coerceIn(0.0, 1_000_000.0)
            val dedReason = entry.deductionReason.trim().take(200)
            val status = PayoutStatus.fromRaw(entry.status).name
            val expectedMs = entry.expectedDateMillis.coerceAtLeast(1L)
            val receivedMs = entry.receivedDateMillis?.coerceAtLeast(1L)
            val note = entry.referenceNote.trim().take(200)

            val colRef = db.collection("users").document(uid).collection("payouts")
            val docRef = if (isNew) colRef.document() else colRef.document(entry.id)
            docPath = docRef.path

            if (isNew) {
                val payload = mapOf<String, Any?>(
                    "userId" to uid,
                    "platform" to platform,
                    "amount" to netAmount,
                    "grossAmount" to gross,
                    "deductionAmount" to ded,
                    "penaltyAmount" to pen,
                    "adjustmentAmount" to adj,
                    "deductionReason" to dedReason,
                    "status" to status,
                    "expectedDateMillis" to expectedMs,
                    "receivedDateMillis" to receivedMs,
                    "referenceNote" to note,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.set(payload).await()
            } else {
                val updates = mutableMapOf<String, Any>(
                    "platform" to platform,
                    "amount" to netAmount,
                    "grossAmount" to gross,
                    "deductionAmount" to ded,
                    "penaltyAmount" to pen,
                    "adjustmentAmount" to adj,
                    "deductionReason" to dedReason,
                    "status" to status,
                    "expectedDateMillis" to expectedMs,
                    "referenceNote" to note,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                updates["receivedDateMillis"] = receivedMs ?: FieldValue.delete()
                docRef.update(updates).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (isNew) OperationType.CREATE else OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun saveShift(shift: WorkShift): Result<Unit> {
        val isNew = shift.id.isBlank()
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/shifts"
        return try {
            val uid = requireUserId()
            val startMs = shift.startTimeMillis.coerceAtLeast(1L)
            val endMs = shift.endTimeMillis.coerceAtLeast(startMs)
            val durationMin = shift.durationMinutes.coerceIn(1L, 1440L)
            val distKm = shift.distanceKm.coerceIn(0.0, 2000.0)
            val platform = shift.platform.trim().take(40).ifEmpty { "Other" }
            val notes = shift.notes.trim().take(200)

            val colRef = db.collection("users").document(uid).collection("shifts")
            val docRef = if (isNew) colRef.document() else colRef.document(shift.id)
            docPath = docRef.path

            if (isNew) {
                val payload = mapOf<String, Any?>(
                    "userId" to uid,
                    "startTimeMillis" to startMs,
                    "endTimeMillis" to endMs,
                    "durationMinutes" to durationMin,
                    "distanceKm" to distKm,
                    "platform" to platform,
                    "notes" to notes,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.set(payload).await()
            } else {
                docRef.update(
                    mapOf(
                        "startTimeMillis" to startMs,
                        "endTimeMillis" to endMs,
                        "durationMinutes" to durationMin,
                        "distanceKm" to distKm,
                        "platform" to platform,
                        "notes" to notes,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (isNew) OperationType.CREATE else OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun saveSavingsGoal(goal: SavingsGoal): Result<Unit> {
        val isNew = goal.id.isBlank()
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/savingsGoals"
        return try {
            val uid = requireUserId()
            val title = goal.title.trim().take(80).ifEmpty { "Savings Goal" }
            val target = goal.targetAmount.coerceIn(1.0, 10_000_000.0)
            val saved = goal.savedAmount.coerceIn(0.0, 10_000_000.0)
            val category = goal.category.trim().take(40).ifEmpty { "General" }
            val targetDate = goal.targetDateMillis?.coerceAtLeast(1L)

            val colRef = db.collection("users").document(uid).collection("savingsGoals")
            val docRef = if (isNew) colRef.document() else colRef.document(goal.id)
            docPath = docRef.path

            if (isNew) {
                val payload = mapOf<String, Any?>(
                    "userId" to uid,
                    "title" to title,
                    "targetAmount" to target,
                    "savedAmount" to saved,
                    "targetDateMillis" to targetDate,
                    "category" to category,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.set(payload).await()
            } else {
                val updates = mutableMapOf<String, Any>(
                    "title" to title,
                    "targetAmount" to target,
                    "savedAmount" to saved,
                    "category" to category,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                updates["targetDateMillis"] = targetDate ?: FieldValue.delete()
                docRef.update(updates).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (isNew) OperationType.CREATE else OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun saveBill(bill: EmiBill): Result<Unit> {
        val isNew = bill.id.isBlank()
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/bills"
        return try {
            val uid = requireUserId()
            val title = bill.title.trim().take(80).ifEmpty { "Monthly Bill" }
            val cat = BillCategory.fromRaw(bill.category).name
            val amount = bill.amount.coerceIn(0.0, 1_000_000.0)
            val dueDay = bill.dueDayOfMonth.coerceIn(1L, 31L)
            val dueDate = bill.dueDateMillis.coerceAtLeast(1L)
            val paidDate = bill.paidDateMillis?.coerceAtLeast(1L)
            val notes = bill.notes.trim().take(200)

            val colRef = db.collection("users").document(uid).collection("bills")
            val docRef = if (isNew) colRef.document() else colRef.document(bill.id)
            docPath = docRef.path

            if (isNew) {
                val payload = mapOf<String, Any?>(
                    "userId" to uid,
                    "title" to title,
                    "category" to cat,
                    "amount" to amount,
                    "dueDayOfMonth" to dueDay,
                    "dueDateMillis" to dueDate,
                    "paid" to bill.paid,
                    "paidDateMillis" to paidDate,
                    "notes" to notes,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.set(payload).await()
            } else {
                val updates = mutableMapOf<String, Any>(
                    "title" to title,
                    "category" to cat,
                    "amount" to amount,
                    "dueDayOfMonth" to dueDay,
                    "dueDateMillis" to dueDate,
                    "paid" to bill.paid,
                    "notes" to notes,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                updates["paidDateMillis"] = paidDate ?: FieldValue.delete()
                docRef.update(updates).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (isNew) OperationType.CREATE else OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun saveLeave(entry: LeaveEntry): Result<Unit> {
        val isNew = entry.id.isBlank()
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/leaves"
        return try {
            val uid = requireUserId()
            val dateMs = entry.dateMillis.coerceAtLeast(1L)
            val type = LeaveType.fromRaw(entry.leaveType).name
            val reason = entry.reason.trim().take(200)

            val colRef = db.collection("users").document(uid).collection("leaves")
            val docRef = if (isNew) colRef.document() else colRef.document(entry.id)
            docPath = docRef.path

            if (isNew) {
                val payload = mapOf<String, Any?>(
                    "userId" to uid,
                    "dateMillis" to dateMs,
                    "leaveType" to type,
                    "reason" to reason,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.set(payload).await()
            } else {
                docRef.update(
                    mapOf(
                        "dateMillis" to dateMs,
                        "leaveType" to type,
                        "reason" to reason,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (isNew) OperationType.CREATE else OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun saveReferral(entry: ReferralEntry): Result<Unit> {
        val isNew = entry.id.isBlank()
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/referrals"
        return try {
            val uid = requireUserId()
            val name = entry.inviteeName.trim().take(80).ifEmpty { "Invited Rider" }
            val phone = entry.inviteePhone.trim().take(20)
            val code = entry.referralCodeUsed.trim().uppercase().take(32).ifEmpty { generateReferralCode(uid) }
            val status = ReferralStatus.fromRaw(entry.status).name
            val reward = entry.rewardAmount.coerceIn(0.0, 100_000.0)
            val invitedMs = entry.invitedAtMillis.coerceAtLeast(1L)

            val colRef = db.collection("users").document(uid).collection("referrals")
            val docRef = if (isNew) colRef.document() else colRef.document(entry.id)
            docPath = docRef.path

            if (isNew) {
                val payload = mapOf<String, Any?>(
                    "userId" to uid,
                    "inviteeName" to name,
                    "inviteePhone" to phone,
                    "referralCodeUsed" to code,
                    "status" to status,
                    "rewardAmount" to reward,
                    "invitedAtMillis" to invitedMs,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.set(payload).await()
            } else {
                docRef.update(
                    mapOf(
                        "inviteeName" to name,
                        "inviteePhone" to phone,
                        "referralCodeUsed" to code,
                        "status" to status,
                        "rewardAmount" to reward,
                        "invitedAtMillis" to invitedMs,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (isNew) OperationType.CREATE else OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteRecord(collectionName: String, documentId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/$collectionName/$documentId"
        return try {
            val uid = requireUserId()
            require(documentId.isNotBlank()) { "Document ID cannot be blank" }
            val docRef = db.collection("users").document(uid).collection(collectionName).document(documentId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun resetAllUserData(keepLanguageCode: String, keepDarkMode: Boolean): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val userDoc = db.collection("users").document(uid)
            docPath = userDoc.path
            val subcollections = listOf(
                "incomes", "expenses", "payouts", "shifts",
                "savingsGoals", "bills", "leaves", "referrals"
            )
            for (sub in subcollections) {
                val snaps = userDoc.collection(sub).get().await()
                if (!snaps.isEmpty) {
                    val chunks = snaps.documents.chunked(400)
                    for (chunk in chunks) {
                        val batch = db.batch()
                        chunk.forEach { d -> batch.delete(d.reference) }
                        batch.commit().await()
                    }
                }
            }
            val resetUpdates = mapOf<String, Any>(
                "mobileNumber" to "",
                "city" to "",
                "photoUri" to FieldValue.delete(),
                "vehicleType" to VehicleType.NONE.name,
                "vehicleName" to "",
                "odometerKm" to 0.0,
                "activePlatforms" to DefaultPlatforms.ALL,
                "darkMode" to keepDarkMode,
                "languageCode" to keepLanguageCode.take(10).ifEmpty { "en" },
                "customDailyHoursGoal" to 8.0,
                "onboardingCompleted" to false,
                "activeShiftStartMillis" to FieldValue.delete(),
                "referredByCode" to FieldValue.delete(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            userDoc.update(resetUpdates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun restoreFromBackupJson(jsonString: String): Result<Int> {
        return try {
            val root = JSONObject(jsonString)
            var restoredCount = 0

            root.optJSONObject("profile")?.let { prof ->
                updateProfile(
                    displayName = prof.optString("displayName").takeIf { it.isNotBlank() },
                    mobileNumber = prof.optString("mobileNumber").takeIf { prof.has("mobileNumber") },
                    city = prof.optString("city"),
                    vehicleType = VehicleType.fromRaw(prof.optString("vehicleType")),
                    vehicleName = prof.optString("vehicleName"),
                    odometerKm = prof.optDouble("odometerKm", 0.0),
                    darkMode = prof.optBoolean("darkMode", true),
                    languageCode = prof.optString("languageCode").takeIf { it.isNotBlank() },
                    customDailyHoursGoal = if (prof.has("customDailyHoursGoal")) prof.optDouble("customDailyHoursGoal", 8.0) else null
                )
            }

            root.optJSONArray("incomes")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    val res = saveIncome(
                        IncomeEntry(
                            platform = o.optString("platform", "Other"),
                            baseAmount = o.optDouble("baseAmount", 0.0),
                            incentiveAmount = o.optDouble("incentiveAmount", 0.0),
                            tipAmount = o.optDouble("tipAmount", 0.0),
                            bonusAmount = o.optDouble("bonusAmount", 0.0),
                            distanceKm = o.optDouble("distanceKm", 0.0),
                            ordersCount = o.optLong("ordersCount", 0L),
                            dateMillis = o.optLong("dateMillis", System.currentTimeMillis()),
                            notes = o.optString("notes", "")
                        )
                    )
                    if (res.isSuccess) restoredCount++
                }
            }

            root.optJSONArray("expenses")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    val res = saveExpense(
                        ExpenseEntry(
                            category = o.optString("category", ExpenseCategory.OTHER.name),
                            amount = o.optDouble("amount", 0.0),
                            petrolPricePerLitre = if (o.has("petrolPricePerLitre") && !o.isNull("petrolPricePerLitre")) o.optDouble("petrolPricePerLitre") else null,
                            petrolLitres = if (o.has("petrolLitres") && !o.isNull("petrolLitres")) o.optDouble("petrolLitres") else null,
                            tripKm = if (o.has("tripKm") && !o.isNull("tripKm")) o.optDouble("tripKm") else null,
                            paid = o.optBoolean("paid", true),
                            dateMillis = o.optLong("dateMillis", System.currentTimeMillis()),
                            notes = o.optString("notes", "")
                        )
                    )
                    if (res.isSuccess) restoredCount++
                }
            }

            root.optJSONArray("payouts")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    val amt = o.optDouble("amount", 0.0)
                    val res = savePayout(
                        PayoutEntry(
                            platform = o.optString("platform", "Other"),
                            grossAmount = if (o.has("grossAmount") && !o.isNull("grossAmount")) o.optDouble("grossAmount") else amt,
                            deductionAmount = if (o.has("deductionAmount") && !o.isNull("deductionAmount")) o.optDouble("deductionAmount") else 0.0,
                            penaltyAmount = if (o.has("penaltyAmount") && !o.isNull("penaltyAmount")) o.optDouble("penaltyAmount") else 0.0,
                            adjustmentAmount = if (o.has("adjustmentAmount") && !o.isNull("adjustmentAmount")) o.optDouble("adjustmentAmount") else 0.0,
                            amount = amt,
                            deductionReason = o.optString("deductionReason", ""),
                            status = o.optString("status", PayoutStatus.PENDING.name),
                            expectedDateMillis = o.optLong("expectedDateMillis", System.currentTimeMillis()),
                            receivedDateMillis = if (o.has("receivedDateMillis") && !o.isNull("receivedDateMillis")) o.optLong("receivedDateMillis") else null,
                            referenceNote = o.optString("referenceNote", "")
                        )
                    )
                    if (res.isSuccess) restoredCount++
                }
            }

            root.optJSONArray("shifts")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    val res = saveShift(
                        WorkShift(
                            startTimeMillis = o.optLong("startTimeMillis", System.currentTimeMillis() - 3600_000L),
                            endTimeMillis = o.optLong("endTimeMillis", System.currentTimeMillis()),
                            durationMinutes = o.optLong("durationMinutes", 60L),
                            distanceKm = o.optDouble("distanceKm", 0.0),
                            platform = o.optString("platform", "Other"),
                            notes = o.optString("notes", "")
                        )
                    )
                    if (res.isSuccess) restoredCount++
                }
            }

            root.optJSONArray("savingsGoals")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    val res = saveSavingsGoal(
                        SavingsGoal(
                            title = o.optString("title", "Goal"),
                            targetAmount = o.optDouble("targetAmount", 1000.0),
                            savedAmount = o.optDouble("savedAmount", 0.0),
                            targetDateMillis = if (o.has("targetDateMillis") && !o.isNull("targetDateMillis")) o.optLong("targetDateMillis") else null,
                            category = o.optString("category", "General")
                        )
                    )
                    if (res.isSuccess) restoredCount++
                }
            }

            root.optJSONArray("bills")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    val res = saveBill(
                        EmiBill(
                            title = o.optString("title", "Bill"),
                            category = o.optString("category", BillCategory.OTHER_BILL.name),
                            amount = o.optDouble("amount", 0.0),
                            dueDayOfMonth = o.optLong("dueDayOfMonth", 5L),
                            dueDateMillis = o.optLong("dueDateMillis", System.currentTimeMillis()),
                            paid = o.optBoolean("paid", false),
                            paidDateMillis = if (o.has("paidDateMillis") && !o.isNull("paidDateMillis")) o.optLong("paidDateMillis") else null,
                            notes = o.optString("notes", "")
                        )
                    )
                    if (res.isSuccess) restoredCount++
                }
            }

            root.optJSONArray("leaves")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    val res = saveLeave(
                        LeaveEntry(
                            dateMillis = o.optLong("dateMillis", System.currentTimeMillis()),
                            leaveType = o.optString("leaveType", LeaveType.LEAVE.name),
                            reason = o.optString("reason", "")
                        )
                    )
                    if (res.isSuccess) restoredCount++
                }
            }

            root.optJSONArray("referrals")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    val res = saveReferral(
                        ReferralEntry(
                            inviteeName = o.optString("inviteeName", "Rider"),
                            inviteePhone = o.optString("inviteePhone", ""),
                            referralCodeUsed = o.optString("referralCodeUsed", "GIG-REF"),
                            status = o.optString("status", ReferralStatus.INVITED.name),
                            rewardAmount = o.optDouble("rewardAmount", 0.0),
                            invitedAtMillis = o.optLong("invitedAtMillis", System.currentTimeMillis())
                        )
                    )
                    if (res.isSuccess) restoredCount++
                }
            }

            Result.success(restoredCount)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    companion object {
        fun createConfiguredFirestore(context: Context): FirebaseFirestore {
            val appCtx = context.applicationContext
            val db = FirebaseFirestore.getInstance(appCtx.getString(R.string.firestore_database_id))
            runCatching {
                db.firestoreSettings = firestoreSettings {
                    setLocalCacheSettings(PersistentCacheSettings.newBuilder().build())
                }
            }
            return db
        }

        fun generateUniqueRiderId(uid: String): String {
            val hash = shaHex(uid).take(6).uppercase()
            return "GL-$hash"
        }

        fun generateReferralCode(uid: String): String {
            val hash = shaHex("ref:$uid").take(6).uppercase()
            return "GIG-$hash"
        }

        private fun shaHex(input: String): String {
            val bytes = MessageDigest.getInstance("SHA-256").digest(input.toByteArray())
            return bytes.joinToString("") { "%02x".format(it) }
        }
    }
}
