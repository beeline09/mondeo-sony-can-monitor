package ru.mondeosonycan.adg.ui

import android.bluetooth.BluetoothDevice
import androidx.annotation.StringRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ru.mondeosonycan.adg.R
import ru.mondeosonycan.adg.settings.ConnectionSettings
import ru.mondeosonycan.adg.settings.ConnectionType
import ru.mondeosonycan.adg.transport.UsbSerialDevices

/** The lists of devices stop growing at this width; in a wider window they sit in the middle. */
private val CONTENT_MAX_WIDTH = 720.dp

/** Choosing how to reach the cluster adapter: a USB serial port, a paired Bluetooth device, or the demo stand over TCP. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConnectionScreen(
    settings: ConnectionSettings,
    statusText: String,
    usbPorts: List<UsbSerialDevices.SerialPort>,
    bluetoothPermissionGranted: Boolean,
    pairedDevices: List<BluetoothDevice>,
    onSelectType: (ConnectionType) -> Unit,
    onSelectStand: (host: String, port: Int) -> Unit,
    onPickUsbPort: (UsbSerialDevices.SerialPort) -> Unit,
    onPickBluetoothDevice: (BluetoothDevice) -> Unit,
    onRequestBluetoothPermission: () -> Unit,
    onRefresh: () -> Unit,
    onBack: () -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.connection_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(painterResource(R.drawable.ic_baseline_arrow_back_24), contentDescription = stringResource(R.string.connection_back))
                    }
                },
                actions = {
                    IconButton(onClick = onRefresh) {
                        Icon(painterResource(R.drawable.ic_baseline_refresh_24), contentDescription = stringResource(R.string.connection_refresh))
                    }
                },
            )
        },
    ) { padding ->
        Box(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .consumeWindowInsets(padding)
                // The keyboard must not cover the lists
                .imePadding(),
            contentAlignment = Alignment.TopCenter,
        ) {
            // The lists stay of a readable width, in the middle of a wide window
            Column(
                Modifier.widthIn(max = CONTENT_MAX_WIDTH).fillMaxSize().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(statusText, style = MaterialTheme.typography.bodyMedium)
                val types = ConnectionType.entries.filter { it != ConnectionType.NOT_SELECTED }
                SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                    types.forEachIndexed { index, type ->
                        SegmentedButton(
                            selected = settings.type == type,
                            onClick = { onSelectType(type) },
                            shape = SegmentedButtonDefaults.itemShape(index, types.size),
                        ) {
                            Text(
                                stringResource(
                                    when (type) {
                                        ConnectionType.USB -> R.string.connection_type_usb
                                        ConnectionType.BLUETOOTH -> R.string.connection_type_bluetooth
                                        else -> R.string.connection_type_stand
                                    }
                                ),
                                maxLines = 1,
                            )
                        }
                    }
                }
                when (settings.type) {
                    ConnectionType.BLUETOOTH -> BluetoothDevices(pairedDevices, bluetoothPermissionGranted, settings.bluetoothAddress, onPickBluetoothDevice, onRequestBluetoothPermission)
                    ConnectionType.DEMO_STAND -> StandAddress(settings, onSelectStand)
                    else -> UsbPorts(usbPorts, settings, onPickUsbPort)
                }
            }
        }
    }
}

@Composable
private fun SectionTitle(@StringRes title: Int) {
    Text(stringResource(title), style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
}

@Composable
private fun UsbPorts(
    ports: List<UsbSerialDevices.SerialPort>,
    settings: ConnectionSettings,
    onPick: (UsbSerialDevices.SerialPort) -> Unit,
) {
    SectionTitle(R.string.connection_usb_section)
    if (ports.isEmpty()) {
        Text(stringResource(R.string.connection_usb_empty), style = MaterialTheme.typography.bodyMedium)
        return
    }
    LazyColumn(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        items(ports, key = { "${it.device.deviceId}:${it.portNumber}" }) { port ->
            DeviceRow(
                title = if (port.driver.ports.size == 1) port.driverName else "${port.driverName}, ${stringResource(R.string.connection_usb_port, port.portNumber)}",
                subtitle = stringResource(R.string.connection_usb_ids, port.device.vendorId, port.device.productId),
                selected = settings.type == ConnectionType.USB && settings.usbDeviceId == port.device.deviceId,
                onClick = { onPick(port) },
            )
        }
    }
}

@Composable
private fun BluetoothDevices(
    devices: List<BluetoothDevice>,
    permissionGranted: Boolean,
    selectedAddress: String,
    onPick: (BluetoothDevice) -> Unit,
    onRequestPermission: () -> Unit,
) {
    SectionTitle(R.string.connection_bluetooth_section)
    if (!permissionGranted) {
        Text(stringResource(R.string.connection_bluetooth_permission), style = MaterialTheme.typography.bodyMedium)
        TextButton(onClick = onRequestPermission) { Text(stringResource(R.string.permission_allow)) }
        return
    }
    if (devices.isEmpty()) {
        Text(stringResource(R.string.connection_bluetooth_empty), style = MaterialTheme.typography.bodyMedium)
        return
    }
    LazyColumn(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        items(devices, key = { it.address }) { device ->
            val name = try {
                device.name
            } catch (e: SecurityException) {
                null
            }
            DeviceRow(
                title = name?.takeIf { it.isNotBlank() } ?: stringResource(R.string.connection_bluetooth_unnamed),
                subtitle = device.address,
                selected = selectedAddress.equals(device.address, ignoreCase = true),
                onClick = { onPick(device) },
            )
        }
    }
}

/** The address of the demo stand: the emulator of the cluster with the firmware of the adapter, on a computer. */
@Composable
private fun StandAddress(settings: ConnectionSettings, onConnect: (host: String, port: Int) -> Unit) {
    SectionTitle(R.string.connection_stand_section)
    Text(stringResource(R.string.connection_stand_hint), style = MaterialTheme.typography.bodyMedium)
    // 10.0.2.2 — как эмулятор Android видит компьютер, на котором работает стенд; на телефоне вводят адрес компьютера в сети
    var host by rememberSaveable(settings.standHost) { mutableStateOf(settings.standHost.ifBlank { "10.0.2.2" }) }
    var port by rememberSaveable(settings.standPort) { mutableStateOf(settings.standPort.toString()) }
    val chosenPort = port.toIntOrNull()?.takeIf { it in 1..65535 }
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Bottom) {
        OutlinedTextField(
            value = host,
            onValueChange = { host = it },
            label = { Text(stringResource(R.string.connection_stand_host)) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
            modifier = Modifier.weight(1f),
        )
        OutlinedTextField(
            value = port,
            onValueChange = { port = it.filter(Char::isDigit).take(5) },
            label = { Text(stringResource(R.string.connection_stand_port)) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.width(128.dp),
        )
        Button(onClick = { chosenPort?.let { onConnect(host, it) } }, enabled = host.isNotBlank() && chosenPort != null) {
            Text(stringResource(R.string.connection_stand_connect))
        }
    }
}

@Composable
private fun DeviceRow(title: String, subtitle: String, selected: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(subtitle, style = MaterialTheme.typography.bodySmall)
        }
        if (selected) AssistChip(onClick = onClick, label = { Text(stringResource(R.string.connection_selected)) })
    }
}
