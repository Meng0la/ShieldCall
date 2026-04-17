package com.personal.shieldcall.data.db

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.personal.shieldcall.data.db.entity.BlockedCallEntity
import com.personal.shieldcall.domain.model.BlockReason
import com.personal.shieldcall.domain.model.RuleAction
import com.personal.shieldcall.domain.model.SmsStatus
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DatabaseInstrumentedTest {
    private lateinit var database: ShieldCallDatabase

    @Before
    fun setUp() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            ShieldCallDatabase::class.java
        ).allowMainThreadQueries().build()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun insertsBlockedCall() = runBlocking {
        database.blockedCallDao().insert(
            BlockedCallEntity(
                phoneNumber = "+5511999990000",
                normalizedNumber = "+5511999990000",
                occurredAtEpochMillis = 1L,
                reason = BlockReason.BLACKLIST.name,
                appliedRule = "Teste",
                action = RuleAction.BLOCK.name,
                smsStatus = SmsStatus.DISABLED.name
            )
        )

        assertEquals(1, database.blockedCallDao().count())
    }
}
