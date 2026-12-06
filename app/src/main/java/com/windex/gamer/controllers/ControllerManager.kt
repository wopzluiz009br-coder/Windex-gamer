package com.windex.gamer.controllers

import android.content.Context
import android.hardware.input.InputManager
import android.view.InputDevice
import android.view.KeyEvent
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow

enum class ControllerAction { BACK, MENU, SWITCH }

enum class ControllerKind(val label: String) {
    XBOX("Xbox"),
    PLAYSTATION("PlayStation"),
    GENERIC("Genérico")
}

data class ConnectedController(val id: Int, val name: String, val kind: ControllerKind)

/**
 * Detecta gamepads conectados (Xbox, PlayStation e genéricos) e traduz botões
 * em ações da interface. D-pad e botão de confirmação chegam pelo sistema de foco
 * do Compose; mouse e teclado são tratados nativamente pelo Compose.
 */
class ControllerManager(context: Context) : InputManager.InputDeviceListener {

    private val inputManager = context.getSystemService(Context.INPUT_SERVICE) as InputManager

    private val _controllers = MutableStateFlow<List<ConnectedController>>(emptyList())
    val controllers: StateFlow<List<ConnectedController>> = _controllers.asStateFlow()

    private val _actions = MutableSharedFlow<ControllerAction>(extraBufferCapacity = 8)
    val actions: SharedFlow<ControllerAction> = _actions.asSharedFlow()

    init {
        refresh()
    }

    fun start() {
        stop()
        runCatching { inputManager.registerInputDeviceListener(this, null) }
        refresh()
    }

    fun stop() {
        runCatching { inputManager.unregisterInputDeviceListener(this) }
    }

    fun refresh() {
        _controllers.value = InputDevice.getDeviceIds().toList().mapNotNull { id ->
            val device = InputDevice.getDevice(id) ?: return@mapNotNull null
            if (device.isVirtual || !isGamepad(device)) return@mapNotNull null
            ConnectedController(id = id, name = device.name, kind = classify(device.name))
        }
    }

    fun translate(keyCode: Int): ControllerAction? = when (keyCode) {
        KeyEvent.KEYCODE_BACK,
        KeyEvent.KEYCODE_BUTTON_B,
        KeyEvent.KEYCODE_ESCAPE -> ControllerAction.BACK

        KeyEvent.KEYCODE_BUTTON_START,
        KeyEvent.KEYCODE_BUTTON_MODE,
        KeyEvent.KEYCODE_MENU,
        KeyEvent.KEYCODE_META_LEFT,
        KeyEvent.KEYCODE_META_RIGHT -> ControllerAction.MENU

        KeyEvent.KEYCODE_BUTTON_Y -> ControllerAction.SWITCH
        else -> null
    }

    fun emit(action: ControllerAction) {
        _actions.tryEmit(action)
    }

    private fun isGamepad(device: InputDevice): Boolean {
        val sources = device.sources
        return (sources and InputDevice.SOURCE_GAMEPAD) == InputDevice.SOURCE_GAMEPAD ||
            (sources and InputDevice.SOURCE_JOYSTICK) == InputDevice.SOURCE_JOYSTICK
    }

    private fun classify(name: String): ControllerKind {
        val lower = name.lowercase()
        return when {
            "xbox" in lower -> ControllerKind.XBOX
            listOf("playstation", "dualshock", "dualsense", "wireless controller", "ps4", "ps5")
                .any { it in lower } -> ControllerKind.PLAYSTATION
            else -> ControllerKind.GENERIC
        }
    }

    override fun onInputDeviceAdded(deviceId: Int) = refresh()

    override fun onInputDeviceRemoved(deviceId: Int) = refresh()

    override fun onInputDeviceChanged(deviceId: Int) = refresh()
}
