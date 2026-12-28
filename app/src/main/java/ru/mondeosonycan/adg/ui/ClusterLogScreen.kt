package ru.mondeosonycan.adg.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import ru.mondeosonycan.adg.R
import ru.mondeosonycan.adg.source.ClusterLink
import ru.mondeosonycan.adg.source.LogLine
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Tags of the console, for the tests. */
internal object ClusterLogScreenTags {
    const val COMMAND = "clusterCommand"
    const val SEND = "clusterSend"
    const val LOG = "clusterLog"
}

/**
 * The console of the exchange with the cluster: every frame of the cluster the adapter forwarded
 * and everything the app sent to the cluster, newest at the end; a field to send any command
 * to the adapter as it is typed.
 */
@Composable
fun ClusterLogScreen(link: ClusterLink, modifier: Modifier = Modifier) {
    val log by link.log.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    var command by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    Column(modifier.fillMaxSize()) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OutlinedTextField(
                value = command,
                onValueChange = { command = it },
                label = { Text(stringResource(R.string.console_command)) },
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyLarge.copy(fontFamily = FontFamily.Monospace),
                modifier = Modifier.weight(1f).testTag(ClusterLogScreenTags.COMMAND),
            )
            IconButton(
                onClick = {
                    // The command is read before the coroutine runs: by then the field is empty
                    val text = command
                    command = ""
                    scope.launch { link.sendRaw(text) }
                },
                enabled = command.isNotBlank(),
                modifier = Modifier.padding(start = 8.dp).testTag(ClusterLogScreenTags.SEND),
            ) {
                Icon(painterResource(R.drawable.ic_baseline_send_24), contentDescription = stringResource(R.string.console_send))
            }
        }
        Row(Modifier.padding(horizontal = 8.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            TextButton(onClick = { scope.launch { link.showList() } }) { Text(stringResource(R.string.console_show_list)) }
            TextButton(onClick = { scope.launch { link.sendRaw(ClusterLink.OFF_COMMAND) } }) { Text(stringResource(R.string.console_cluster_off)) }
            TextButton(onClick = { scope.launch { link.clearLog() } }) { Text(stringResource(R.string.console_clear)) }
        }
        Text(
            stringResource(R.string.console_hint),
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
        )
        // The keyboard must not cover the newest lines
        LazyColumn(Modifier.fillMaxWidth().weight(1f).testTag(ClusterLogScreenTags.LOG), state = listState) {
            items(log) { line -> LogLineView(line) }
        }
        // The newest line is the one to read: the log follows its end
        LaunchedEffect(log.size) { if (log.isNotEmpty()) listState.scrollToItem(log.size - 1) }
    }
}

@Composable
private fun LogLineView(line: LogLine) {
    val time = remember(line.time) { TIME.format(Date(line.time)) }
    Surface(
        color = if (line.fromCluster) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.surface,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    painterResource(
                        if (line.fromCluster) R.drawable.ic_baseline_arrow_back_24 else R.drawable.ic_baseline_send_24
                    ),
                    contentDescription = stringResource(if (line.fromCluster) R.string.console_from_cluster else R.string.console_to_cluster),
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    line.text,
                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f).padding(start = 8.dp),
                )
                Text(time, style = MaterialTheme.typography.labelSmall)
            }
            if (line.note.isNotEmpty()) {
                Text(line.note, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

private val TIME = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
