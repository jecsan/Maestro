package maestro.cli.runner

import maestro.orchestra.workspace.WorkspaceExecutionPlanner.ExecutionPlan
import java.util.concurrent.ConcurrentLinkedQueue

class WorkQueue(
    private val basePlan: ExecutionPlan,
) {
    private val queue = ConcurrentLinkedQueue(basePlan.flowsToRun)
    val totalFlows: Int = basePlan.flowsToRun.size

    fun next(): ExecutionPlan? {
        val flow = queue.poll() ?: return null
        return ExecutionPlan(
            flowsToRun = listOf(flow),
            sequence = basePlan.sequence,
            workspaceConfig = basePlan.workspaceConfig,
        )
    }

    fun isEmpty(): Boolean = queue.isEmpty()
}
