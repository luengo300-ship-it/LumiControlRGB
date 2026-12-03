package cl.inacap.lumicontrolrgb

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import cl.inacap.lumicontrolrgb.device.VirtualDeviceService
import cl.inacap.lumicontrolrgb.screens.ControlScreen
import cl.inacap.lumicontrolrgb.screens.WelcomeScreen
import cl.inacap.lumicontrolrgb.ui.theme.LumiControlRGBTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            LumiControlRGBTheme {
                val device = remember { VirtualDeviceService() }
                var snapshot by remember { mutableStateOf(device.snapshot()) }
                var showControl by rememberSaveable { mutableStateOf(false) }

                Surface(modifier = Modifier.fillMaxSize()) {
                    if (showControl) {
                        ControlScreen(
                            snapshot = snapshot,
                            onCommand = { command ->
                                device.send(command)
                                snapshot = device.snapshot()
                            },
                            onConnect = {
                                device.connect()
                                snapshot = device.snapshot()
                            },
                            onDisconnect = {
                                device.disconnect()
                                snapshot = device.snapshot()
                            },
                            onBack = { showControl = false }
                        )
                    } else {
                        WelcomeScreen(onEnter = { showControl = true })
                    }
                }
            }
        }
    }
}