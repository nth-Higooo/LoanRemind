package vn.amaz.loanremind

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import vn.amaz.loanremind.core.ui.theme.LoanRemindTheme
import vn.amaz.loanremind.navigation.LoanRemindNavigation

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LoanRemindTheme {
                Surface(modifier = Modifier.fillMaxSize()) { LoanRemindNavigation() }
            }
        }
    }
}
