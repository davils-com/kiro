/*
 * Copyright 2026 Davils
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.davils.kiro.application.addon.job

import com.davils.kiro.application.addon.job.config.jobs
import com.davils.kiro.application.addon.job.fixture.Counter
import com.davils.kiro.application.addon.job.fixture.Plant
import com.davils.kiro.application.addon.job.fixture.TICKS
import com.davils.kiro.application.addon.job.fixture.board
import com.davils.kiro.application.addon.job.fixture.counting
import com.davils.kiro.application.addon.job.fixture.job
import com.davils.kiro.application.addon.job.fixture.scoped
import com.davils.kiro.application.addon.job.fixture.yaml
import com.davils.kore.testing.HostileFragments
import com.davils.kron.core.trigger.every
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.string.shouldNotContain
import kotlin.time.Duration.Companion.hours

private const val MARKER: String = "hostile-marker"

private val QUOTING: Set<Char> = setOf('\'', '\\', '\n', '\r')

private fun cronSettingOf(fragment: String): String {
    val text = (MARKER + fragment).filterNot { character -> character in QUOTING }
    return yaml("jobs:", "  ${TICKS.value}:", "    cron: '$text'")
}

class AttackTest : FunSpec({
    test("shows no hostile text of the settings in a refusal or a record") {
        scoped { scope ->
            HostileFragments.all.forEach { fragment ->
                val plant = Plant()
                plant.write(scope = scope, path = "config://jobs.yaml", text = cronSettingOf(fragment))
                val refusal = plant.refused(scope, config = { jobs() }) { job(counting(Counter())) }
                refusal.shouldNotBeNull()
                refusal.toString() shouldNotContain MARKER
                val records = plant.logging.logger.records
                records.forEach { record -> record.message shouldNotContain MARKER }
            }
        }
    }

    test("shows no action, option or message of a failure in a value or a record") {
        scoped { scope ->
            val plant = Plant()
            val application = plant.started(scope) {
                job(TICKS, every(1.hours)) {
                    isPersistent = false
                    options { timeout = 2.hours }
                    action { error(MARKER) }
                }
            }
            val job = application.job(TICKS)
            val _ = job.runNow()
            plant.failures.awaitCount(1)
            job.toString() shouldNotContain MARKER
            job.definition.toString() shouldNotContain MARKER
            application.board.toString() shouldNotContain MARKER
            val records = plant.logging.logger.records
            records.forEach { record ->
                record.message shouldNotContain MARKER
                record.toString() shouldNotContain MARKER
            }
            val _ = application.stop()
        }
    }
})
