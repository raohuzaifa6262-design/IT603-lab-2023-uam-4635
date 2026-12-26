package pk.edu.mnsuam.it603lab

import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTextInput
import org.junit.Rule
import org.junit.Test

class RegistrationUiTest {
    @get:Rule val rule = createAndroidComposeRule<MainActivity>()

    @Test
    fun invalidCnic_disablesRegister() {
        rule.onNodeWithText("CNIC (13 digits)").performTextInput("12345")
        rule.onNodeWithText("Register").assertIsNotEnabled()
    }

    @Test
    fun validCnic_enablesRegister() {
        rule.onNodeWithText("CNIC (13 digits)").performTextInput("3630212345671")
        rule.onNodeWithText("Register").assertIsEnabled()
    }
}
