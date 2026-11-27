package com.example.multistoreapp1001.presentation.registerSeller

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.multistoreapp1001.ui.theme.MultiStoreApp1001Theme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(sdk = [34])
class RegisterSellerScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun registerSellerScreen_displaysTitle() {
        composeTestRule.setContent {
            MultiStoreApp1001Theme {
                RegisterSellerScreen(
                    onBack = {},
                    onFinishRegisterSeller = {},
                )
            }
        }

        composeTestRule
            .onNodeWithText("Registro del Vendedor")
            .assertIsDisplayed()
    }

    @Test
    fun registerSellerScreen_displaysBackButton() {
        composeTestRule.setContent {
            MultiStoreApp1001Theme {
                RegisterSellerScreen(
                    onBack = {},
                    onFinishRegisterSeller = {},
                )
            }
        }

        composeTestRule
            .onNodeWithContentDescription("Volver")
            .assertIsDisplayed()
    }

    @Test
    fun registerSellerScreen_displaysImage() {
        composeTestRule.setContent {
            MultiStoreApp1001Theme {
                RegisterSellerScreen(
                    onBack = {},
                    onFinishRegisterSeller = {},
                )
            }
        }

        composeTestRule
            .onNodeWithContentDescription("Registrarme como Vendedor")
            .assertIsDisplayed()
    }

    @Test
    fun registerSellerScreen_clickBackButton_triggersOnBackCallback() {
        var backClicked = false

        composeTestRule.setContent {
            MultiStoreApp1001Theme {
                RegisterSellerScreen(
                    onBack = { backClicked = true },
                    onFinishRegisterSeller = {},
                )
            }
        }

        composeTestRule
            .onNodeWithContentDescription("Volver")
            .performClick()

        assertTrue("Expected onBack callback to be triggered", backClicked)
    }
}