package ru.mondeosonycan.adg.transport

import android.content.Context
import android.hardware.usb.UsbDevice
import android.hardware.usb.UsbManager
import com.hoho.android.usbserial.driver.CdcAcmSerialDriver
import com.hoho.android.usbserial.driver.ProbeTable
import com.hoho.android.usbserial.driver.UsbSerialDriver
import com.hoho.android.usbserial.driver.UsbSerialProber

/** Serial ports of the USB devices that are attached right now. */
object UsbSerialDevices {

    class SerialPort(val device: UsbDevice, val driver: UsbSerialDriver, val portNumber: Int) {
        val driverName: String
            get() = driver.javaClass.simpleName.replace("SerialDriver", "")
    }

    /** Adapters the original app was made for: CP2102 and the STM32 virtual COM port. */
    private val knownAdapters = setOf(0x10C4 to 0xEA60, 0x483 to 0x5740)

    private val defaultProber = UsbSerialProber.getDefaultProber()
    private val customProber = UsbSerialProber(
        ProbeTable().addProduct(0x16d0, 0x087e, CdcAcmSerialDriver::class.java) // Digispark CDC
    )
    private val stm32Prober = UsbSerialProber(
        ProbeTable().addProduct(0x483, 0x5740, CdcAcmSerialDriver::class.java)
    )

    fun usbManager(context: Context) = context.getSystemService(Context.USB_SERVICE) as UsbManager

    private fun portsOf(device: UsbDevice): List<SerialPort> {
        val driver = defaultProber.probeDevice(device)
            ?: customProber.probeDevice(device)
            ?: stm32Prober.probeDevice(device)
            ?: return emptyList()
        return driver.ports.indices.map { SerialPort(device, driver, it) }
    }

    private fun attachedDevices(context: Context) = usbManager(context).deviceList.values.sortedBy { it.deviceId }

    /** One entry per port of every attached device that a serial driver is known for. */
    fun list(context: Context): List<SerialPort> = attachedDevices(context).flatMap { portsOf(it) }

    /** The port with the given number of the device, or its first port when there is no such one. */
    fun find(context: Context, deviceId: Int, port: Int): SerialPort? =
        attachedDevices(context).firstOrNull { it.deviceId == deviceId }
            ?.let { portsOf(it) }
            ?.let { ports -> ports.firstOrNull { it.portNumber == port } ?: ports.firstOrNull() }

    /** The attached adapter the app was made for, whatever its current device id is. */
    fun findKnown(context: Context): List<SerialPort> = attachedDevices(context)
        .filter { (it.vendorId to it.productId) in knownAdapters }
        .flatMap { portsOf(it) }
}
