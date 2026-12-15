package com.avakinradar.app.monitor

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ForegroundInfo
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.avakinradar.app.data.OfferCheckPipeline
import com.avakinradar.app.data.CheckEvent
import com.avakinradar.app.data.CheckState
import com.avakinradar.app.data.CheckSummary
import com.avakinradar.app.data.RenderedStoreClient
import com.avakinradar.app.data.SnapshotRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

class MonitorWorker(context: Context, parameters: WorkerParameters) : CoroutineWorker(context, parameters) {
    override suspend fun getForegroundInfo(): ForegroundInfo = MonitorForegroundNotification.create(applicationContext)

    override suspend fun doWork(): Result {
        val repository = SnapshotRepository(applicationContext)
        val settings = repository.settings()
        val manual = inputData.getBoolean(KEY_MANUAL, false)
        if (!manual && !settings.monitoringEnabled) return Result.success()

        return try {
            val outcome = OfferCheckPipeline(
                store = repository,
                fetchOffers = { emit -> RenderedStoreClient(applicationContext).fetchOffers(emit) },
                workId = id.toString()
            ).run { phase -> setProgress(workDataOf(MonitorScheduler.PROGRESS_PHASE to phase)) }

            if (outcome.summary.state == CheckState.SUCCEEDED && repository.settings().monitoringEnabled) {
                ChangeNotifications.publish(applicationContext, outcome.changes, repository.settings())
            }
            // Both success and failure have a persisted, visible result. A failed catalog read must
            // not look like an endlessly queued retry or replace the previous valid snapshot.
            Result.success()
        } catch (cancelled: CancellationException) {
            val stoppedAt = System.currentTimeMillis()
            val stopReason = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) getStopReason() else -1
            val stopDescription = "WorkManager остановил задачу: stopReason=$stopReason, runAttemptCount=$runAttemptCount, isStopped=$isStopped."
            // Cancellation has already reached this coroutine. Persist only bounded diagnostic
            // metadata in a non-cancellable context; never let a slow store write mask the
            // original cancellation or keep the worker alive indefinitely.
            withContext(NonCancellable) {
                withTimeoutOrNull(3_000L) {
                    repository.saveFailure(CheckSummary(
                        checkedAt = stoppedAt,
                        state = CheckState.FAILED,
                        error = "$stopDescription Попробуйте запустить проверку ещё раз.",
                        workId = id.toString()
                    ))
                    repository.appendEvent(CheckEvent(stoppedAt, "worker_stopped", stopDescription))
                }
            }
            throw cancelled
        } catch (error: Exception) {
            // This covers persistence/worker-level errors that happened outside the pipeline.
            repository.saveFailure(CheckSummary(
                checkedAt = System.currentTimeMillis(),
                state = CheckState.FAILED,
                error = error.message ?: "Не удалось завершить проверку магазина.",
                workId = id.toString()
            ))
            Result.failure(workDataOf(ERROR_MESSAGE to (error.message ?: "Не удалось завершить фоновую проверку.")))
        }
    }

    companion object {
        const val KEY_MANUAL = "manual_check"
        const val ERROR_MESSAGE = "worker_error_message"
    }
}
