package mcc.app.i18n

import mcc.machine.BoardError
import mcc.machine.RejectCode
import mcc.machine.StartResult
import mcc.machine.StopReason
import mcc.recipe.Mode
import mcc.recipe.RecipeRunner
import mcc.recipe.Segment
import mcc.recipe.Step

/** Every text a strings object can produce, for a fixed set of arguments: used to check a refactor changes no wording. */
object TextDump {
    private val UNKNOWN = Any()
    private val ints = listOf(0, 1, 2, 5, 37, 59, 60, 61, 90, 95, 120, 125, 130, 3600, 3725)
    private val steps = Mode.values().flatMap { m ->
        listOf(
            Step.Machine(mode = m, segments = listOf(Segment(45))),
            Step.Machine(mode = m, segments = listOf(Segment(60, 2, 100, true))),
            Step.Machine(mode = m, segments = listOf(Segment(125, 5))),
            Step.Machine(mode = m, segments = listOf(Segment(600, 7, 0, false))),
            Step.Machine(mode = m, segments = listOf(Segment(90, 1, 0, true))),
            Step.Machine(mode = m, segments = listOf(Segment(30, 3), Segment(30, 8))),
            Step.Machine(mode = m, segments = listOf(Segment(3600, 0, 120))),
        )
    }
    private val events: List<RecipeRunner.Event?> = listOf(null, RecipeRunner.Event.Finished, RecipeRunner.Event.StepDone,
        RecipeRunner.Event.Paused, RecipeRunner.Event.Stopped(StopReason.LID_OPENED, null), RecipeRunner.Event.Stopped(null, "x"),
        RecipeRunner.Event.CannotStart(StartResult.Rejected("why", RejectCode.TOO_LONG, 30)),
        RecipeRunner.Event.WrongAmount(null, 100, 900), RecipeRunner.Event.WrongAmount(50, 100, 900), RecipeRunner.Event.WrongAmount(1000, 100, 900))

    private fun samples(t: Class<*>): List<Any?> = when (t) {
        Int::class.javaPrimitiveType -> ints
        Int::class.javaObjectType -> ints + null
        Long::class.javaPrimitiveType -> listOf(0L, 1L, 999L, 59_000L, 61_000L, 3_600_000L, 5_400_000L, 90_061_000L)
        Long::class.javaObjectType -> listOf(0L, 61_000L, 3_600_000L, null)
        Double::class.javaPrimitiveType -> listOf(0.0, 0.5, 1.0, 1.5, 2.25, 12.0)
        Float::class.javaPrimitiveType -> listOf(0f, 0.5f, 1f, 1.5f)
        Boolean::class.javaPrimitiveType -> listOf(false, true)
        String::class.java -> listOf("Alpha", "b c")
        Step.Machine::class.java -> steps
        StartResult.Rejected::class.java -> RejectCode.values().map { StartResult.Rejected("reason-$it", it, 7) } +
            listOf(StartResult.Rejected("m", RejectCode.MODE_DISABLED, 0), StartResult.Rejected("m", RejectCode.MODE_DISABLED, 3))
        RecipeRunner.Event::class.java -> events
        mcc.recipe.Recipe::class.java -> listOf(null, mcc.recipe.Recipe("f", "x", "t", steps = emptyList()),
            mcc.recipe.Recipe("f", "program-soup", "t", source = mcc.recipe.Source(kind = "program"), steps = emptyList()),
            mcc.recipe.Recipe("f", "program-clean", "t", source = mcc.recipe.Source(kind = "program"), steps = emptyList()))
        else -> if (t.isEnum) t.enumConstants.toList() + null else listOf(UNKNOWN)
    }

    fun dump(obj: Any): String = buildString {
        val methods = obj.javaClass.methods.filter {
            it.returnType == String::class.java && it.declaringClass != Any::class.java && it.name != "toString" &&
                !it.name.startsWith("component") && java.lang.reflect.Modifier.isPublic(it.modifiers)
        }.sortedBy { it.name + it.parameterTypes.joinToString { p -> p.simpleName } }
        for (m in methods) {
            val pools = m.parameterTypes.map { samples(it) }
            if (pools.any { it == listOf(UNKNOWN) }) { append(m.name).append(" SKIPPED ").append(m.parameterTypes.toList()).append('\n'); continue }
            val n = if (pools.isEmpty()) 1 else pools.maxOf { it.size }
            val seen = HashSet<List<Any?>>()
            for (i in 0 until n) {
                val args = pools.mapIndexed { j, p -> p[(i * (j + 1) + j) % p.size] }
                if (!seen.add(args)) continue
                val out = try { m.invoke(obj, *args.toTypedArray()) as String? } catch (e: java.lang.reflect.InvocationTargetException) { "!" + e.cause!!.javaClass.simpleName }
                append(m.name).append(args.joinToString(",", "(", ")")).append(" = ").append(out).append('\n')
            }
        }
        val ev = obj.javaClass.methods.firstOrNull { it.name == "event" }
        if (ev != null) for (e in events) append("event(").append(e).append(") = ").append(ev.invoke(obj, e)).append('\n')
        append("locale = ").append(obj.javaClass.methods.first { it.name == "getLocale" }.invoke(obj)).append('\n')
    }
}
