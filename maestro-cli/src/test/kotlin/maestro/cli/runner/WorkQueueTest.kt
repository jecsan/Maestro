package maestro.cli.runner

import maestro.orchestra.WorkspaceConfig
import maestro.orchestra.workspace.WorkspaceExecutionPlanner.ExecutionPlan
import maestro.orchestra.workspace.WorkspaceExecutionPlanner.FlowSequence
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.nio.file.Path
import java.util.Collections
import java.util.concurrent.CyclicBarrier
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

class WorkQueueTest {

    private fun flowPath(name: String): Path = Path.of("/flows/$name.yaml")

    private fun makePlan(
        flowNames: List<String>,
        sequence: FlowSequence = FlowSequence(emptyList()),
        config: WorkspaceConfig = WorkspaceConfig(),
    ): ExecutionPlan {
        return ExecutionPlan(
            flowsToRun = flowNames.map { flowPath(it) },
            sequence = sequence,
            workspaceConfig = config,
        )
    }

    @Test
    fun `next returns single-flow plans in order`() {
        val plan = makePlan(listOf("login", "checkout", "settings"))
        val queue = WorkQueue(plan)

        val first = queue.next()!!
        assertEquals(listOf(flowPath("login")), first.flowsToRun)

        val second = queue.next()!!
        assertEquals(listOf(flowPath("checkout")), second.flowsToRun)

        val third = queue.next()!!
        assertEquals(listOf(flowPath("settings")), third.flowsToRun)
    }

    @Test
    fun `next returns null when empty`() {
        val plan = makePlan(listOf("only"))
        val queue = WorkQueue(plan)

        queue.next()
        assertNull(queue.next())
    }

    @Test
    fun `totalFlows is correct`() {
        val plan = makePlan(listOf("a", "b", "c", "d"))
        val queue = WorkQueue(plan)

        assertEquals(4, queue.totalFlows)

        // totalFlows should not change after pulling items
        queue.next()
        queue.next()
        assertEquals(4, queue.totalFlows)
    }

    @Test
    fun `returned plans preserve sequence and config`() {
        val sequence = FlowSequence(
            flows = listOf(flowPath("setup")),
            continueOnFailure = false,
        )
        val config = WorkspaceConfig(
            baselineBranch = "develop",
        )
        val plan = makePlan(listOf("flow1", "flow2"), sequence = sequence, config = config)
        val queue = WorkQueue(plan)

        val result = queue.next()!!
        assertEquals(sequence, result.sequence)
        assertEquals(config, result.workspaceConfig)
    }

    @Test
    fun `isEmpty returns true only when all flows consumed`() {
        val plan = makePlan(listOf("a", "b"))
        val queue = WorkQueue(plan)

        assertTrue(!queue.isEmpty())
        queue.next()
        assertTrue(!queue.isEmpty())
        queue.next()
        assertTrue(queue.isEmpty())
    }

    @Test
    fun `concurrent consumers get unique flows`() {
        val flowNames = (1..20).map { "flow_$it" }
        val plan = makePlan(flowNames)
        val queue = WorkQueue(plan)

        val threadCount = 4
        val collectedPaths = Collections.synchronizedList(mutableListOf<Path>())
        val executor = Executors.newFixedThreadPool(threadCount)
        val barrier = CyclicBarrier(threadCount)

        repeat(threadCount) {
            executor.submit {
                barrier.await() // ensure all threads start pulling at roughly the same time
                while (true) {
                    val nextPlan = queue.next() ?: break
                    collectedPaths.addAll(nextPlan.flowsToRun)
                }
            }
        }

        executor.shutdown()
        assertTrue(executor.awaitTermination(5, TimeUnit.SECONDS))

        // All 20 flows consumed, no duplicates
        assertEquals(20, collectedPaths.size)
        assertEquals(20, collectedPaths.toSet().size)

        // Every original flow is present
        val expectedPaths = flowNames.map { flowPath(it) }.toSet()
        assertEquals(expectedPaths, collectedPaths.toSet())
    }

    @Test
    fun `empty plan produces empty queue`() {
        val plan = makePlan(emptyList())
        val queue = WorkQueue(plan)

        assertEquals(0, queue.totalFlows)
        assertTrue(queue.isEmpty())
        assertNull(queue.next())
    }
}
