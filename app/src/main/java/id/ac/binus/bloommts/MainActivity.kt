package id.ac.binus.bloommts

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.remember
import id.ac.binus.bloommts.data.repository.InMemoryCycleRepository
import id.ac.binus.bloommts.data.repository.LocalLearnRepository
import id.ac.binus.bloommts.ui.navigation.AppNavigation
import id.ac.binus.bloommts.ui.theme.BloomMTSTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContent {
            BloomMTSTheme {
                val repository = remember {
                    InMemoryCycleRepository()
                }

                val learnRepository = remember {
                    LocalLearnRepository()
                }

                AppNavigation(repository = repository, learnRepository = learnRepository)
            }
        }
    }
}