package com.example.myapplication.ui.more

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.myapplication.R
import com.example.myapplication.ui.components.AppTopBar

@Composable
fun MoreScreen(
    onProgress: () -> Unit,
    onCompleted: () -> Unit,
    onData: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = { AppTopBar(title = stringResource(R.string.menu_more)) },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
            ) {
                Column {
                    MoreRow(
                        iconRes = R.drawable.ic_monitoring,
                        title = stringResource(R.string.title_progress),
                        subtitle = stringResource(R.string.subtitle_progress),
                        onClick = onProgress,
                        testTag = "more_progress",
                    )
                    HorizontalDivider(modifier = Modifier.padding(start = 16.dp))
                    MoreRow(
                        iconRes = R.drawable.ic_task_alt,
                        title = stringResource(R.string.title_completed_workouts),
                        subtitle = stringResource(R.string.subtitle_completed_workouts),
                        onClick = onCompleted,
                        testTag = "more_completed",
                    )
                    HorizontalDivider(modifier = Modifier.padding(start = 16.dp))
                    MoreRow(
                        iconRes = R.drawable.ic_database,
                        title = stringResource(R.string.title_data),
                        subtitle = stringResource(R.string.subtitle_data),
                        onClick = onData,
                        testTag = "more_data",
                    )
                }
            }
        }
    }
}

@Composable
private fun MoreRow(
    iconRes: Int,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    testTag: String,
) {
    ListItem(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .testTag(testTag)
            .clickable(onClick = onClick),
        leadingContent = {
            Icon(
                painter = painterResource(iconRes),
                contentDescription = null,
                modifier = Modifier.size(24.dp),
            )
        },
        headlineContent = {
            Text(text = title, style = MaterialTheme.typography.titleMedium)
        },
        supportingContent = {
            Text(text = subtitle, style = MaterialTheme.typography.bodyMedium)
        },
        trailingContent = {
            Icon(
                painter = painterResource(R.drawable.ic_chevron_right),
                contentDescription = null,
                modifier = Modifier.size(24.dp),
            )
        },
    )
}
