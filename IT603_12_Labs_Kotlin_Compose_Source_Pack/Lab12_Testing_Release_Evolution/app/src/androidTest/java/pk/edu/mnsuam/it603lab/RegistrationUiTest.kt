package pk.edu.mnsuam.it603lab

import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTextInput
import org.junit.Rule
import org.junit.Test

class RegistrationUiTest {
    @get:Rule val rule = createComposeRule()

    @Test
    fun invalidCnic_disablesRegister() {
        rule.setContent { Lab12TestingScreen() }
        rule.onNodeWithText("CNIC (13 digits)").performTextInput("12345")
        rule.onNodeWithText("Register").assertIsNotEnabled()
    }
}
