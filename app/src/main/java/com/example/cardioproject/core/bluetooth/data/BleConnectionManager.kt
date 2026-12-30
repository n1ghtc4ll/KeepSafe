package com.example.cardioproject.core.bluetooth.data

import android.Manifest
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothGatt
import android.bluetooth.BluetoothGattCallback
import android.bluetooth.BluetoothGattCharacteristic
import android.bluetooth.BluetoothGattDescriptor
import android.bluetooth.BluetoothProfile
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import androidx.core.content.ContextCompat
import android.os.Build
import android.os.Handler
import android.os.Looper
import androidx.annotation.MainThread
import android.util.Log
import androidx.annotation.RequiresPermission
import com.example.cardioproject.core.bluetooth.domain.ConnectionState
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow

class BleConnectionManager(
    private val context: Context,
    private val bluetoothAdapter: BluetoothAdapter
) {
    private val _connectionState = MutableStateFlow<ConnectionState>(ConnectionState.Disconnected)
    val connectionState = _connectionState.asStateFlow()

    private var bluetoothGatt: BluetoothGatt? = null

    private val _heartRateBpm = MutableSharedFlow<Int>(extraBufferCapacity = 64)
    val heartRateBpm: SharedFlow<Int> = _heartRateBpm.asSharedFlow()

    private val _batteryLevel = MutableStateFlow<Int?>(null)
    val batteryLevel = _batteryLevel.asStateFlow()

    private val handler = Handler(Looper.getMainLooper())
    private var target: BluetoothDevice? = null
    private var lastStreamingDevice: BluetoothDevice? = null
    private var workoutActive = false

    @MainThread
    fun setWorkoutActive(active: Boolean) {
        workoutActive = active
    }

    private var retries = 0
    private companion object {
        const val INITIAL_CONNECTION_TIMEOUT_MS = 15_000L
        const val RECONNECT_TIMEOUT_MS = 5_000L
        const val HEART_RATE_TIMEOUT_MS = 5_000L
    }

    private val reconnect = Runnable { openConnection() }
    private val timeout = Runnable {
        if (_connectionState.value == ConnectionState.Connected) {
            Log.w("BLE_DEBUG", "Heart rate stream timed out")
            closeConnection()
            openConnection()
        } else {
            Log.w("BLE_DEBUG", "GATT connection timed out")
            retry(-1)
        }
    }

    // Application-scoped singleton. Bluetooth broadcasts can originate outside the app UID.
    private val adapterReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            if (intent.action != BluetoothAdapter.ACTION_STATE_CHANGED || target == null) return
            val state = intent.getIntExtra(BluetoothAdapter.EXTRA_STATE, BluetoothAdapter.ERROR)
            Log.d("BLE_DEBUG", "Adapter state=$state")
            when (state) {
                BluetoothAdapter.STATE_TURNING_OFF, BluetoothAdapter.STATE_OFF -> waitForAdapter()
                BluetoothAdapter.STATE_ON -> {
                    closeConnection()
                    retries = 0
                    openConnection()
                }
            }
        }
    }

    init {
        ContextCompat.registerReceiver(
            context.applicationContext,
            adapterReceiver,
            IntentFilter(BluetoothAdapter.ACTION_STATE_CHANGED),
            ContextCompat.RECEIVER_EXPORTED
        )
    }

    private fun waitForAdapter() {
        closeConnection()
        _connectionState.value = ConnectionState.Disconnected
    }

    private fun restartTimeout(delayMs: Long) {
        handler.removeCallbacks(timeout)
        handler.postDelayed(timeout, delayMs)
    }

    private fun withCurrentGatt(gatt: BluetoothGatt, action: () -> Unit) {
        handler.post {
            if (gatt !== bluetoothGatt) return@post
            try {
                action()
            } catch (e: SecurityException) {
                permissionLost(e)
            } catch (e: IllegalStateException) {
                Log.w("BLE_DEBUG", "GATT unavailable", e)
                retry(-1)
            }
        }
    }

    private val gattCallback = object : BluetoothGattCallback() {
        @RequiresPermission(Manifest.permission.BLUETOOTH_CONNECT)
        override fun onConnectionStateChange(gatt: BluetoothGatt, status: Int, newState: Int) {
            withCurrentGatt(gatt) {
                when {
                    status != BluetoothGatt.GATT_SUCCESS ||
                        newState == BluetoothProfile.STATE_DISCONNECTED -> retry(status)
                    newState == BluetoothProfile.STATE_CONNECTED &&
                        !gatt.discoverServices() -> retry(-1)
                }
            }
        }

        @RequiresPermission(Manifest.permission.BLUETOOTH_CONNECT)
        override fun onServicesDiscovered(gatt: BluetoothGatt, status: Int) {
            withCurrentGatt(gatt) {
                if (status != BluetoothGatt.GATT_SUCCESS) return@withCurrentGatt retry(status)
                val hr = gatt.getService(BleConstants.HEART_RATE_SERVICE_UUID)
                    ?.getCharacteristic(BleConstants.HEART_RATE_CHARACTERISTIC_UUID)
                if (hr == null || !enableHeartRateNotifications(gatt, hr)) retry(-1)
            }
        }

        @Deprecated("Callback for API 24–32")
        override fun onCharacteristicChanged(gatt: BluetoothGatt, characteristic: BluetoothGattCharacteristic) {
            characteristic.value?.let { onCharacteristicChanged(gatt, characteristic, it) }
        }

        override fun onCharacteristicChanged(
            gatt: BluetoothGatt,
            characteristic: BluetoothGattCharacteristic,
            value: ByteArray
        ) {
            if (characteristic.uuid == BleConstants.HEART_RATE_CHARACTERISTIC_UUID) {
                val measurement = HeartRateParser.parse(value) ?: return

                withCurrentGatt(gatt) {
                    if (_connectionState.value != ConnectionState.Connected) {
                        lastStreamingDevice = gatt.device
                        Log.d("BLE_DEBUG", "Heart rate stream started")
                        _connectionState.value = ConnectionState.Connected
                    }
                    retries = 0
                    restartTimeout(HEART_RATE_TIMEOUT_MS)
                    _heartRateBpm.tryEmit(measurement.heartRateBpm)
                }
            }
        }

        @RequiresPermission(Manifest.permission.BLUETOOTH_CONNECT)
        override fun onDescriptorWrite(
            gatt: BluetoothGatt,
            descriptor: BluetoothGattDescriptor,
            status: Int
        ) {
            if (descriptor.uuid != BleConstants.CLIENT_CHARACTERISTIC_CONFIG_UUID) return
            withCurrentGatt(gatt) {
                if (status != BluetoothGatt.GATT_SUCCESS) return@withCurrentGatt retry(status)
                gatt.getService(BleConstants.BATTERY_SERVICE_UUID)
                    ?.getCharacteristic(BleConstants.BATTERY_CHARACTERISTIC_UUID)
                    ?.let { gatt.readCharacteristic(it) }
            }
        }

        @Deprecated("Callback for API 24–32")
        override fun onCharacteristicRead(
            gatt: BluetoothGatt,
            characteristic: BluetoothGattCharacteristic,
            status: Int
        ) {
            characteristic.value?.let { onCharacteristicRead(gatt, characteristic, it, status) }
        }

        override fun onCharacteristicRead(
            gatt: BluetoothGatt,
            characteristic: BluetoothGattCharacteristic,
            value: ByteArray,
            status: Int
        ) {
            if (status == BluetoothGatt.GATT_SUCCESS && characteristic.uuid == BleConstants.BATTERY_CHARACTERISTIC_UUID) {
                val battery = value.firstOrNull()?.toInt()?.and(0xFF) ?: return
                withCurrentGatt(gatt) { _batteryLevel.value = battery }
            }
        }
    }

    @RequiresPermission(Manifest.permission.BLUETOOTH_CONNECT)
    private fun enableHeartRateNotifications(
        gatt: BluetoothGatt,
        characteristics: BluetoothGattCharacteristic
    ): Boolean {
        if (!gatt.setCharacteristicNotification(characteristics, true)) return false

        val descriptor = characteristics.getDescriptor(
            BleConstants.CLIENT_CHARACTERISTIC_CONFIG_UUID
        ) ?: return false

        val payload = BluetoothGattDescriptor.ENABLE_NOTIFICATION_VALUE

        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU)
            gatt.writeDescriptor(descriptor, payload) == android.bluetooth.BluetoothStatusCodes.SUCCESS
        else {
            @Suppress("DEPRECATION")
            descriptor.value = payload
            @Suppress("DEPRECATION")
            gatt.writeDescriptor(descriptor)
        }
    }

    @MainThread
    @RequiresPermission(Manifest.permission.BLUETOOTH_CONNECT)
    fun connect(macAddress: String) {
        val device = try {
            bluetoothAdapter.getRemoteDevice(macAddress)
        } catch (e: IllegalArgumentException) {
            if (target == null) _connectionState.value = ConnectionState.Error(-1, "Невалидный MAC-адрес")
            return
        }
        if (device == target) return
        closeConnection()
        target = device
        retries = 0
        openConnection()
    }

    @android.annotation.SuppressLint("MissingPermission")
    private fun openConnection() {
        val device = target ?: return
        _connectionState.value = ConnectionState.Connecting
        try {
            if (!bluetoothAdapter.isEnabled) return waitForAdapter()
            val timeoutMs = if (device == lastStreamingDevice) {
                RECONNECT_TIMEOUT_MS
            } else {
                INITIAL_CONNECTION_TIMEOUT_MS
            }
            Log.d("BLE_DEBUG", "Opening GATT, retry=$retries, timeout=$timeoutMs ms")
            @Suppress("DEPRECATION")
            bluetoothGatt = device.connectGatt(context, false, gattCallback, BluetoothDevice.TRANSPORT_LE)
            if (bluetoothGatt == null) retry(-1)
            else restartTimeout(timeoutMs)
        } catch (e: SecurityException) {
            permissionLost(e)
        } catch (e: IllegalStateException) {
            Log.w("BLE_DEBUG", "Bluetooth unavailable", e)
            retry(-1)
        }
    }

    private fun retry(status: Int) {
        closeConnection()
        if (!bluetoothAdapter.isEnabled) return waitForAdapter()
        if (!workoutActive && retries >= 5) {
            target = null
            _connectionState.value = ConnectionState.Error(status, "Не удалось восстановить связь")
            return
        }
        val delayMs = 1000L shl retries.coerceAtMost(5)
        retries++
        Log.w("BLE_DEBUG", "GATT status=$status, retry in $delayMs ms")
        _connectionState.value = ConnectionState.Connecting
        handler.postDelayed(reconnect, delayMs)
    }

    private fun permissionLost(error: SecurityException) {
        Log.w("BLE_DEBUG", "Bluetooth permission lost", error)
        disconnect()
        _connectionState.value = ConnectionState.Error(-1, "Нет доступа к Bluetooth")
    }

    @MainThread
    fun disconnect() {
        target = null
        closeConnection()
        _connectionState.value = ConnectionState.Disconnected
    }

    @android.annotation.SuppressLint("MissingPermission")
    private fun closeConnection() {
        handler.removeCallbacks(timeout)
        handler.removeCallbacks(reconnect)
        val oldGatt = bluetoothGatt
        if (oldGatt != null) _heartRateBpm.tryEmit(0)
        bluetoothGatt = null
        _batteryLevel.value = null
        runCatching { oldGatt?.close() }
            .onFailure { Log.w("BLE_DEBUG", "GATT close failed", it) }
    }
}