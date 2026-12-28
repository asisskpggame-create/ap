package com.lifeos.feature.tasks.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.lifeos.core.common.PersianDigits
import com.lifeos.core.common.calendar.JalaliDate
import com.lifeos.feature.tasks.R
import com.lifeos.feature.tasks.TaskListItem
import com.lifeos.feature.tasks.TopicPageState

/** P4-1f. Stateless. `percent == null` is shown as "no tasks yet", never as 0%. */
@Composable
fun TopicPageScreen(state: TopicPageState, onOpenTask: (TaskListItem) -> Unit, modifier: Modifier = Modifier) {
    val stats = state.stats
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Column(modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(state.topic.title, style = MaterialTheme.typography.titleLarge)
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    val progress = stats.percent?.let { stringResource(R.string.topic_progress, PersianDigits.toPersian("$it")) }
                        ?: stringResource(R.string.topic_no_tasks)
                    Text(progress, style = MaterialTheme.typography.titleMedium)
                    Text(stringResource(R.string.topic_counts, PersianDigits.toPersian("${stats.completedCount}"), PersianDigits.toPersian("${stats.totalCount}")))
                    Text(stringResource(R.string.topic_overdue, PersianDigits.toPersian("${stats.overdueCount}")))
                    stats.nearestDeadline?.let {
                        Text(stringResource(R.string.topic_deadline, JalaliDate.fromGregorian(it).persian()))
                    }
                }
            }
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(state.tasks, key = { it.task.id.value }) { TaskRow(it, onOpenTask) }
            }
        }
    }
}
