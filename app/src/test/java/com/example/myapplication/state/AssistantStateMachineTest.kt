package com.example.myapplication.state

import app.cash.turbine.test
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AssistantStateMachineTest {

    @Test
    fun testHappyPathTransition() = runTest {
        val stateMachine = AssistantStateMachine(this)

        stateMachine.uiState.test {
            // Initial State is Idle
            assertEquals(AssistantState.Idle, awaitItem())

            stateMachine.sendMessage("hello")

            // 1. Typing
            val state1 = awaitItem()
            assertTrue(state1 is AssistantState.Typing)
            assertEquals("hello", (state1 as AssistantState.Typing).text)

            // 2. Validating
            val state2 = awaitItem()
            assertTrue(state2 is AssistantState.Validating)
            assertEquals("hello", (state2 as AssistantState.Validating).text)

            // 3. Processing
            val state3 = awaitItem()
            assertTrue(state3 is AssistantState.Processing)
            assertEquals("hello", (state3 as AssistantState.Processing).text)

            // 4. Responding (streams typewriter characters)
            var lastRespondingState: AssistantState.Responding? = null
            while (true) {
                val nextState = awaitItem()
                if (nextState is AssistantState.Responding) {
                    lastRespondingState = nextState
                } else if (nextState is AssistantState.Idle) {
                    break
                }
            }

            assertTrue(lastRespondingState != null)
            assertEquals("hello", lastRespondingState!!.text)
            assertEquals("Hello! I am your local assistant. How can I help you today?", lastRespondingState.response)
        }
    }

    @Test
    fun testCancellationMidFlow() = runTest {
        val stateMachine = AssistantStateMachine(this)

        stateMachine.uiState.test {
            assertEquals(AssistantState.Idle, awaitItem())

            stateMachine.sendMessage("first message")

            // Advance through Typing and Validating
            assertTrue(awaitItem() is AssistantState.Typing)
            assertTrue(awaitItem() is AssistantState.Validating)
            
            // Should now be in Processing
            val processingState = awaitItem()
            assertTrue(processingState is AssistantState.Processing)
            assertEquals("first message", (processingState as AssistantState.Processing).text)

            // Send a new message while in processing
            stateMachine.sendMessage("second message")

            // The flow should cancel the old job and start a new pipeline
            // Typing for the second message should emit
            val typingState2 = awaitItem()
            assertTrue(typingState2 is AssistantState.Typing)
            assertEquals("second message", (typingState2 as AssistantState.Typing).text)

            assertTrue(awaitItem() is AssistantState.Validating)
            assertTrue(awaitItem() is AssistantState.Processing)

            // Drain typewriter emissions and check final completion
            var lastRespondingState: AssistantState.Responding? = null
            while (true) {
                val nextState = awaitItem()
                if (nextState is AssistantState.Responding) {
                    lastRespondingState = nextState
                } else if (nextState is AssistantState.Idle) {
                    break
                }
            }

            assertTrue(lastRespondingState != null)
            assertEquals("second message", lastRespondingState!!.text)
            assertEquals("I processed your prompt: \"second message\". I am here in offline mode!", lastRespondingState.response)
        }
    }

    @Test
    fun testTimeoutHandling() = runTest {
        val stateMachine = AssistantStateMachine(this)

        stateMachine.uiState.test {
            assertEquals(AssistantState.Idle, awaitItem())

            // "trigger_timeout" will delay processing for 10s (exceeding 8s timeout limit)
            stateMachine.sendMessage("trigger_timeout")

            assertTrue(awaitItem() is AssistantState.Typing)
            assertTrue(awaitItem() is AssistantState.Validating)
            assertTrue(awaitItem() is AssistantState.Processing)

            // Should time out and move directly to Error state
            val errorState = awaitItem()
            assertTrue(errorState is AssistantState.Error)
            assertEquals("trigger_timeout", (errorState as AssistantState.Error).text)
            assertEquals("Processing timed out (8s limit exceeded)", errorState.errorMessage)
        }
    }
}
