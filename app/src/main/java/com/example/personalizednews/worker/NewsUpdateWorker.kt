package com.example.personalizednews.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.personalizednews.NewsApplication
import kotlinx.coroutines.flow.first

class NewsUpdateWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {
    override suspend fun doWork(): Result = runCatching {
        val container = (applicationContext as NewsApplication).container
        val category = container.repository.preferredCategory.first()
        container.repository.refresh(category)
    }.fold(
        onSuccess = { Result.success() },
        onFailure = { Result.retry() }
    )
}
