package ru.mondeosonycan.adg.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.ui.res.painterResource
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.core.content.ContextCompat
import androidx.compose.ui.unit.dp
import ru.mondeosonycan.adg.R
import ru.mondeosonycan.adg.protocol.EmulatorStore
import ru.mondeosonycan.adg.protocol.HeadUnitPreset
import ru.mondeosonycan.adg.protocol.HeadUnitProfile
import ru.mondeosonycan.adg.protocol.PhoneCall
import ru.mondeosonycan.adg.protocol.PhoneEntry
import ru.mondeosonycan.adg.protocol.PhoneState
import ru.mondeosonycan.adg.protocol.UsbSource
import ru.mondeosonycan.adg.protocol.UsbState

private val PRESETS = listOf(
    HeadUnitPreset.SONY to R.string.hu_sony,
    HeadUnitPreset.FORD_6000CD to R.string.hu_6000cd,
    HeadUnitPreset.FORD_6006CD to R.string.hu_6006cd,
    HeadUnitPreset.FORD_6500CD to R.string.hu_6500cd,
    HeadUnitPreset.SONY_6CD to R.string.hu_sony_6cd,
    HeadUnitPreset.SONY_DAB to R.string.hu_sony_dab,
    HeadUnitPreset.BLAUPUNKT_FX to R.string.hu_blaupunkt,
    HeadUnitPreset.BLAUPUNKT_NX to R.string.hu_blaupunkt_nx,
    HeadUnitPreset.FORD_MCA to R.string.hu_mca,
)

/**
 * The head unit the app depicts for the cluster, with the devices around it. A unit sets its devices;
 * from there every switch is on its own and the unit becomes "its own configuration".
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HeadUnitScreen(
    headUnit: HeadUnitProfile,
    menuShown: Boolean,
    onChange: (HeadUnitProfile) -> Unit,
    onMenuShown: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
    ) {
        Text(stringResource(R.string.hu_intro), style = MaterialTheme.typography.bodySmall)
        Text(stringResource(R.string.hu_preset), style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(top = 12.dp))
        // A chip goes under the others when the screen is too narrow for all of them
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
            itemVerticalAlignment = Alignment.CenterVertically,
        ) {
            PRESETS.forEach { (preset, label) ->
                FilterChip(
                    selected = headUnit.preset == preset,
                    onClick = { onChange(headUnit.withPreset(preset)) },
                    label = { Text(stringResource(label)) },
                )
            }
            FilterChip(
                selected = headUnit.preset == HeadUnitPreset.CUSTOM,
                onClick = { onChange(headUnit.customized()) },
                label = { Text(stringResource(R.string.hu_custom)) },
            )
        }
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            itemVerticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(top = 12.dp),
        ) {
            FilterChip(
                selected = menuShown,
                onClick = { onMenuShown(!menuShown) },
                label = { Text(stringResource(R.string.hu_menu)) },
            )
        }
        Text(stringResource(R.string.hu_menu_hint), style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 4.dp))
        if (headUnit.isDefault) {
            Text(
                text = stringResource(R.string.hu_default_note),
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(top = 4.dp),
            )
        }
        DeviceSwitch(R.string.hu_cd_text, R.string.hu_cd_text_hint, headUnit.cdText) { onChange(headUnit.customized().copy(cdText = it)) }
        DeviceSwitch(R.string.hu_changer, R.string.hu_changer_hint, headUnit.changer) { onChange(headUnit.customized().copy(changer = it)) }
        DeviceSwitch(R.string.hu_phone, R.string.hu_phone_hint, headUnit.phone) { onChange(headUnit.customized().copy(phone = it)) }
        DeviceSwitch(R.string.hu_dab, R.string.hu_dab_hint, headUnit.dab) { onChange(headUnit.customized().copy(dab = it)) }
        DeviceSwitch(R.string.hu_nav, R.string.hu_nav_hint, headUnit.navigation) { onChange(headUnit.customized().copy(navigation = it)) }
        DeviceSwitch(R.string.hu_aux, R.string.hu_aux_hint, headUnit.aux) { onChange(headUnit.customized().copy(aux = it)) }
        DeviceSwitch(R.string.hu_usb, R.string.hu_usb_hint, headUnit.usb) { onChange(headUnit.customized().copy(usb = it)) }
        DeviceSwitch(R.string.hu_ipod, R.string.hu_ipod_hint, headUnit.ipod) { onChange(headUnit.customized().copy(ipod = it)) }
    }
}

/** A switch with what it changes on the cluster under it. */
@Composable
private fun DeviceSwitch(label: Int, hint: Int?, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Column(Modifier.fillMaxWidth().padding(top = 4.dp)) {
        LabeledSwitch(label = label, checked = checked, onCheckedChange = onCheckedChange)
        if (hint != null) {
            Text(stringResource(hint), style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(start = 4.dp))
        }
    }
}

/** The screen "Phone" of the cluster: its text line, the phone book it shows in «Телеф. книга» and the lists of its calls. */
@Composable
fun PhoneScreen(phone: PhoneState, store: EmulatorStore, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
        Text(stringResource(R.string.phone_intro), style = MaterialTheme.typography.bodySmall)
        LabeledField(
            value = phone.text,
            label = R.string.phone_text,
            maxLength = 8,
            modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
            onChange = { text -> store.updatePhone { it.copy(text = text) } },
        )
        PhoneBook(phone.book, store)
        PhoneCalls(phone, store)
    }
}

/**
 * The lists of calls of the items «Пропущ. вызовы», «Вход. звон.» and «Исх. звон.»: where they come from —
 * the sample ones or the call log of the phone — and whether OK on the cluster dials at once. Both take
 * a permission of the phone, asked for here when the switch is turned on.
 */
@Composable
private fun PhoneCalls(phone: PhoneState, store: EmulatorStore) {
    val context = LocalContext.current
    val callLogPermission = Manifest.permission.READ_CALL_LOG
    val callPermission = Manifest.permission.CALL_PHONE
    fun granted(permission: String) = ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED
    val requestCallLog = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { grantedNow ->
        store.updatePhone { it.copy(callLog = grantedNow) }
    }
    val requestCall = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { grantedNow ->
        store.updatePhone { it.copy(directDial = grantedNow) }
    }
    Column(Modifier.padding(top = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(stringResource(R.string.phone_calls), style = MaterialTheme.typography.titleSmall)
        DeviceSwitch(R.string.phone_calls_phone, R.string.phone_calls_phone_hint, phone.callLog) { on ->
            if (on && !granted(callLogPermission)) requestCallLog.launch(callLogPermission) else store.updatePhone { it.copy(callLog = on) }
        }
        DeviceSwitch(R.string.phone_calls_direct, R.string.phone_calls_direct_hint, phone.directDial) { on ->
            if (on && !granted(callPermission)) requestCall.launch(callPermission) else store.updatePhone { it.copy(directDial = on) }
        }
        Text(
            stringResource(if (phone.callLog) R.string.phone_calls_phone else R.string.phone_calls_sample),
            style = MaterialTheme.typography.bodySmall,
        )
        CallList(R.string.phone_calls_incoming, phone.calls.incoming)
        CallList(R.string.phone_calls_outgoing, phone.calls.outgoing)
        CallList(R.string.phone_calls_missed, phone.calls.missed)
    }
}

/** One list of calls as the cluster shows it: every line with what it shows and the number OK dials. */
@Composable
private fun CallList(label: Int, calls: List<PhoneCall>) {
    Column {
        Text(stringResource(label), style = MaterialTheme.typography.bodyMedium)
        if (calls.isEmpty()) {
            Text(stringResource(R.string.phone_calls_none), style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(start = 8.dp))
        }
        calls.forEach { call ->
            Text(
                if (call.name.isBlank()) call.number else "${call.name} · ${call.number}",
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(start = 8.dp),
            )
        }
    }
}

/**
 * The phone book: a name and a number for every line, a way to remove one and to add another. The
 * cluster asks for the whole book when «Телеф. книга» is opened and takes [PhoneState.BOOK_PAGE] lines.
 */
@Composable
private fun PhoneBook(book: List<PhoneEntry>, store: EmulatorStore) {
    Column(Modifier.padding(top = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(stringResource(R.string.phone_book), style = MaterialTheme.typography.titleSmall)
        Text(stringResource(R.string.phone_book_hint), style = MaterialTheme.typography.bodySmall)
        if (book.isEmpty()) {
            Text(stringResource(R.string.phone_book_empty), style = MaterialTheme.typography.bodySmall)
        }
        book.forEachIndexed { index, entry ->
            fun change(line: PhoneEntry) = store.updatePhoneBook { it.toMutableList().also { lines -> lines[index] = line } }
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    LabeledField(
                        value = entry.name,
                        label = R.string.phone_book_name,
                        maxLength = PhoneState.NAME_MAX,
                        modifier = Modifier.weight(1f),
                        onChange = { text -> change(entry.copy(name = text)) },
                    )
                    IconButton(onClick = { store.updatePhoneBook { lines -> lines.filterIndexed { other, _ -> other != index } } }) {
                        Icon(
                            painterResource(R.drawable.ic_baseline_remove_circle_outline_24),
                            contentDescription = stringResource(R.string.phone_book_remove),
                        )
                    }
                }
                LabeledField(
                    value = entry.number,
                    label = R.string.phone_book_number,
                    maxLength = PhoneState.NUMBER_MAX,
                    modifier = Modifier.fillMaxWidth(),
                    onChange = { text -> change(entry.copy(number = text)) },
                )
            }
        }
        if (book.size < PhoneState.BOOK_PAGE) {
            TextButton(onClick = { store.updatePhoneBook { it + PhoneEntry() } }) {
                Icon(painterResource(R.drawable.ic_baseline_add_24), contentDescription = null)
                Text(stringResource(R.string.phone_book_add), modifier = Modifier.padding(start = 8.dp))
            }
        }
    }
}

/** The screen of a USB, iPod or Bluetooth module on the cluster. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun UsbScreen(usb: UsbState, store: EmulatorStore, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
        Text(stringResource(R.string.usb_intro), style = MaterialTheme.typography.bodySmall)
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            itemVerticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(top = 12.dp),
        ) {
            UsbSource.entries.forEach { source ->
                FilterChip(
                    selected = usb.source == source,
                    onClick = { store.updateUsb { it.copy(source = source) } },
                    label = { Text(source.label) },
                )
            }
        }
        LabeledField(
            value = usb.text,
            label = R.string.usb_text,
            maxLength = 8,
            modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
            onChange = { text -> store.updateUsb { it.copy(text = text) } },
        )
    }
}
