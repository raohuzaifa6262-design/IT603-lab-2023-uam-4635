package pk.edu.mnsuam.it603lab

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ValidationTest {
    @Test
    fun validCnic_accepts13DigitsOnly() {
        assertTrue(isValidCnic("3630212345671"))
        assertFalse(isValidCnic("12345"))
        assertFalse(isValidCnic("36302-1234567-1"))
    }

    @Test
    fun validPhone_acceptsPakistanMobileFormat() {
        assertTrue(isValidPhone("03001234567"))
        assertFalse(isValidPhone("04001234567"))
        assertFalse(isValidPhone("0300123"))
    }

    @Test
    fun validLandSize_rejectsZeroAndNegative() {
        assertTrue(isValidLandSize("5.5"))
        assertFalse(isValidLandSize("0"))
        assertFalse(isValidLandSize("-2"))
        assertFalse(isValidLandSize("abc"))
    }
}
