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

package com.davils.kiro.ui.ai.fixture

import androidx.compose.ui.graphics.Color
import com.davils.kiro.ui.ai.RunState
import com.davils.kiro.ui.ai.agent.AgentProfile
import com.davils.kiro.ui.ai.agent.AgentStyles
import com.davils.kiro.ui.ai.agent.AgentTool
import com.davils.kiro.ui.ai.chainofthought.ChainOfThoughtStyles
import com.davils.kiro.ui.ai.chainofthought.StepState
import com.davils.kiro.ui.ai.chainofthought.ThoughtStep
import com.davils.kiro.ui.ai.confirmation.ConfirmationStyles
import com.davils.kiro.ui.ai.disclosure.defaultDisclosureStyle
import com.davils.kiro.ui.ai.inlinecitation.InlineCitationStyles
import com.davils.kiro.ui.ai.plan.PlanOutline
import com.davils.kiro.ui.ai.plan.PlanStyles
import com.davils.kiro.ui.ai.reasoning.ReasoningStyles
import com.davils.kiro.ui.ai.sources.Source
import com.davils.kiro.ui.ai.sources.SourcesStyles
import com.davils.kiro.ui.ai.subagent.SubagentStyles
import com.davils.kiro.ui.ai.task.TaskItem
import com.davils.kiro.ui.ai.task.TaskStyles
import com.davils.kiro.ui.ai.tool.ToolCall
import com.davils.kiro.ui.ai.tool.ToolStyles
import com.davils.kiro.ui.core.Theme

internal fun reasoningSamples(): List<ValueSample> {
    val theme = Theme.light()
    val groups = listOf(
        sourceSamples(theme),
        taskSamples(theme),
        reasoningStyleSamples(theme),
        thoughtSamples(theme),
        toolSamples(theme),
        confirmationSamples(theme),
        planSamples(theme),
        subagentSamples(theme),
        agentSamples(theme),
        citationSamples(theme),
    )
    return groups.flatten()
}

private fun sourceSamples(theme: Theme): List<ValueSample> {
    val disclosure = defaultDisclosureStyle(theme)
    val source = Source(title = "Guide", address = "example.com")
    val sources = SourcesStyles.Default.resolve(theme)
    return listOf(
        ValueSample(
            name = "DisclosureStyle",
            value = disclosure,
            copy = disclosure.copy(),
            changed = disclosure.copy(headerColor = Color.Red),
        ),
        ValueSample(name = "Source", value = source, copy = source.copy(), changed = source.copy(quote = "Quoted")),
        ValueSample(
            name = "SourcesStyle",
            value = sources,
            copy = sources.copy(),
            changed = sources.copy(linkColor = Color.Red),
        ),
    )
}

private fun taskSamples(theme: Theme): List<ValueSample> {
    val item = TaskItem(text = "Read")
    val task = TaskStyles.Default.resolve(theme)
    return listOf(
        ValueSample(name = "TaskItem", value = item, copy = item.copy(), changed = item.copy(files = listOf("a.kt"))),
        ValueSample(name = "TaskStyle", value = task, copy = task.copy(), changed = task.copy(itemColor = Color.Red)),
    )
}

private fun reasoningStyleSamples(theme: Theme): List<ValueSample> {
    val reasoning = ReasoningStyles.Default.resolve(theme)
    return listOf(
        ValueSample(
            name = "ReasoningStyle",
            value = reasoning,
            copy = reasoning.copy(),
            changed = reasoning.copy(thinking = "Pondering"),
        ),
    )
}

private fun thoughtSamples(theme: Theme): List<ValueSample> {
    val step = ThoughtStep(label = "Search")
    val chain = ChainOfThoughtStyles.Default.resolve(theme)
    return listOf(
        ValueSample(
            name = "ThoughtStep",
            value = step,
            copy = step.copy(),
            changed = step.copy(state = StepState.Active),
        ),
        ValueSample(
            name = "ChainOfThoughtStyle",
            value = chain,
            copy = chain.copy(),
            changed = chain.copy(activeColor = Color.Red),
        ),
    )
}

private fun toolSamples(theme: Theme): List<ValueSample> {
    val call = ToolCall(input = "{}")
    val tool = ToolStyles.Default.resolve(theme, RunState.Running)
    return listOf(
        ValueSample(name = "ToolCall", value = call, copy = call.copy(), changed = call.copy(output = "done")),
        ValueSample(name = "ToolStyle", value = tool, copy = tool.copy(), changed = tool.copy(stateColor = Color.Red)),
    )
}

private fun confirmationSamples(theme: Theme): List<ValueSample> {
    val confirmation = ConfirmationStyles.Default.resolve(theme)
    return listOf(
        ValueSample(
            name = "ConfirmationStyle",
            value = confirmation,
            copy = confirmation.copy(),
            changed = confirmation.copy(approveLabel = "Allow"),
        ),
    )
}

private fun planSamples(theme: Theme): List<ValueSample> {
    val outline = PlanOutline(title = "Plan", steps = listOf("One"))
    val plan = PlanStyles.Default.resolve(theme)
    return listOf(
        ValueSample(
            name = "PlanOutline",
            value = outline,
            copy = outline.copy(),
            changed = outline.copy(description = "Short"),
        ),
        ValueSample(name = "PlanStyle", value = plan, copy = plan.copy(), changed = plan.copy(stepColor = Color.Red)),
    )
}

private fun subagentSamples(theme: Theme): List<ValueSample> {
    val subagent = SubagentStyles.Default.resolve(theme, RunState.Running)
    return listOf(
        ValueSample(
            name = "SubagentStyle",
            value = subagent,
            copy = subagent.copy(),
            changed = subagent.copy(taskColor = Color.Red),
        ),
    )
}

private fun agentSamples(theme: Theme): List<ValueSample> {
    val tool = AgentTool(name = "search")
    val profile = AgentProfile(name = "Helper", tools = listOf(tool))
    val agent = AgentStyles.Default.resolve(theme)
    return listOf(
        ValueSample(name = "AgentTool", value = tool, copy = tool.copy(), changed = tool.copy(schema = "{}")),
        ValueSample(name = "AgentProfile", value = profile, copy = profile.copy(), changed = profile.copy(model = "m")),
        ValueSample(name = "AgentStyle", value = agent, copy = agent.copy(), changed = agent.copy(toolsLabel = "Kit")),
    )
}

private fun citationSamples(theme: Theme): List<ValueSample> {
    val citation = InlineCitationStyles.Default.resolve(theme)
    return listOf(
        ValueSample(
            name = "InlineCitationStyle",
            value = citation,
            copy = citation.copy(),
            changed = citation.copy(pillColor = Color.Red),
        ),
    )
}
