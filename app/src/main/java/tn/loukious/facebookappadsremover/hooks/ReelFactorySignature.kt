package tn.loukious.facebookappadsremover.hooks

/**
 * Stable *shape* of Facebook's reel button factory, not its obfuscated name.
 *
 * 578 had 19 parameters; 580 added a trailing boolean. 584 changed slot 15 to
 * Function1. 587 inserted a second primary-text wrapper before the two labels.
 * Clear that optional secondary text so a copied native Like/count handler
 * cannot survive in Download; preserve trailing flags from the real native
 * button used as the template.
 */
internal object ReelFactorySignature {
    private const val SESSION = "com.facebook.auth.usersession.FbUserSession"
    private const val FUNCTION1 = "kotlin.jvm.functions.Function1"

    data class Layout internal constructor(val extraPrimary: Int) {
        /** Map a known 578 slot around the additional 587 secondary text. */
        fun argumentIndex(knownSlot: Int): Int =
            knownSlot + if (knownSlot >= 3) extraPrimary else 0

        fun copyTemplate(template: Array<Any?>): Array<Any?> =
            template.copyOf().also { args ->
                // 587's extra wrapper is optional and null-guarded by the native
                // button wrapper. Its native value may contain Like/count
                // text and callbacks; our button needs no secondary count.
                if (extraPrimary == 1) args[3] = null
            }
    }

    fun accepts(types: List<String>): Boolean = layout(types) != null

    fun layout(types: List<String>): Layout? {
        if (types.firstOrNull() != SESSION) return null
        return (0..1).firstNotNullOfOrNull { extra ->
            val layout = Layout(extra)
            fun slot(index: Int): String? = types.getOrNull(layout.argumentIndex(index))
            val slot6 = slot(6)
            val slot7 = slot(7)
            val slot8 = slot(8)
            val slot15 = slot(15)
            if (types.size < 19 + extra ||
                (extra == 1 && types[2] != types[3]) ||
                slot(3) != slot(4) ||
                !isBoolean(slot6) || !isBoolean(slot7) ||
                // Facebook declares the test-id slot as Object (String values
                // are accepted); the following caption/metadata slots are String or CharSequence.
                slot8 !in setOf("java.lang.Object", "java.lang.String", "java.lang.CharSequence") ||
                (9..10).any { slot(it) !in setOf("java.lang.String", "java.lang.CharSequence", "java.lang.Object") } ||
                (11..14).any { slot(it) != FUNCTION1 } ||
                (slot15 != "int" && slot15 != "java.lang.Integer" && slot15 != FUNCTION1) ||
                types.drop(layout.argumentIndex(16)).any { it != "boolean" }
            ) null else layout
        }
    }

    private fun isBoolean(type: String?): Boolean =
        type == "boolean" || type == "java.lang.Boolean"
}
