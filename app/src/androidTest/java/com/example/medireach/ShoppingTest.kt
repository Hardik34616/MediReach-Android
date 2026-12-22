package com.example.medireach

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import org.junit.Rule
import org.junit.Test

class ShoppingTest {
    @get:Rule val ui = createAndroidComposeRule<MainActivity>()
    private fun text(value: String) = ui.onNodeWithText(value)
    private fun button(value: String) = ui.onNodeWithContentDescription(value)
    private fun enter(field: String, value: String) = ui.onNodeWithTag(field).performTextInput(value)
    private fun click(label: String) = text(label).performScrollTo().performClick()
    private fun signOut() {
        button("Profile").performClick()
        click("Sign out")
        text("Sign in with phone").assertExists()
    }

    @Test fun searchFilterBuyAndSignOut() {
        text("Sign in with Google").performClick()
        button("Search medicines").performTextInput("dewdrop")
        text("Dewdrop").assertExists()
        button("Clear search").performClick()
        button("Search medicines").performTextInput("D3")
        text("Vitamins").performClick()
        button("Filters").performClick()
        text("Highest price first").performClick()
        text("Apply filters").performClick()
        text("Vitamin D3").assertIsDisplayed().performClick()
        button("Increase quantity").performClick()
        text("₹698").assertExists()
        text("Reviews").performClick().assertIsSelected()
        ui.onNodeWithText("No reviews yet", substring = true).assertExists()
        text("Usage info").performClick()
        text("Add to cart").performClick()
        text("Total  ₹698").assertExists()
        click("Continue to checkout")
        click("UPI")
        click("Place demo order")
        click("Track order")
        ui.onNodeWithText("Demo order #", substring = true).assertExists()
        click("View all orders")
        button("Orders").assertIsSelected()
        signOut()
    }

    @Test fun registrationPrescriptionAndTracking() {
        val number = "9" + System.currentTimeMillis().toString().takeLast(9)
        text("Sign up").performClick()
        enter("Mobile number (+91)", number)
        click("Get demo code")
        val code = ui.onNodeWithTag("otp").fetchSemanticsNode().config[androidx.compose.ui.semantics.SemanticsProperties.Text].first().text
        enter("Verification code", code)
        click("Verify code")
        button("Avatar 3").performClick()
        enter("Display name", "Mira")
        click("Create profile")
        text("Hi, Mira").assertExists()
        button("Medicines").performClick()
        text("Categories").performClick()
        text("Tablets").performClick()
        text("Cardova").performClick()
        text("Add to cart").performClick()
        text("Continue to checkout").assertIsNotEnabled()
        click("Upload prescription")
        click("Use demo prescription")
        click("Submit for review")
        ui.waitUntil(10000) { ui.onAllNodesWithText("Approved by simulated pharmacist").fetchSemanticsNodes().isNotEmpty() }
        click("Done")
        click("Continue to checkout")
        click("Deliver to a new address")
        click("Add address")
        enter("Flat, building and street", "15 Park Road")
        enter("Locality and city", "Bengaluru")
        enter("PIN code", "560038")
        click("Save and select")
        click("Cash on delivery")
        click("Place demo order")
        click("View all orders")
        text("Track order").assertExists()
        signOut()
        text("Sign in with phone").performClick()
        enter("Mobile number (+91)", number)
        click("Get demo code")
        val second = ui.onNodeWithTag("otp").fetchSemanticsNode().config[androidx.compose.ui.semantics.SemanticsProperties.Text].first().text
        enter("Verification code", second)
        click("Verify code")
        text("Hi, Mira").assertExists()
        button("Orders").performClick()
        text("Track order").assertExists()
        signOut()
    }
}
