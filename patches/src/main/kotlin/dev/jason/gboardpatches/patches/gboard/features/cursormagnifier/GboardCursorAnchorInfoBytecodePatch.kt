package dev.jason.gboardpatches.patches.gboard.features.cursormagnifier

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import dev.jason.gboardpatches.patches.gboard.shared.gboardPatchesExtensionCarrierPatch
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.RuntimeAbiCatalog
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.RuntimeCallEmitter
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.RuntimeCallId
import dev.jason.gboardpatches.patches.shared.Constants.COMPATIBILITY_GBOARD

internal val gboardCursorAnchorInfoBytecodePatch = bytecodePatch(
    description = "Forwards InputMethodService.onUpdateCursorAnchorInfo to GboardCursorMagnifierPopup for near-cursor loupe placement.",
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    dependsOn(gboardPatchesExtensionCarrierPatch)

    execute {
        val abi = RuntimeAbiCatalog.abi(RuntimeCallId.CURSOR_MAGNIFIER_UPDATE_CURSOR_ANCHOR_INFO)
        val invokeCall = RuntimeCallEmitter.invoke(
            RuntimeCallId.CURSOR_MAGNIFIER_UPDATE_CURSOR_ANCHOR_INFO,
            "p1",
        )
        var hookedCount = 0

        // 1. Hook every existing onUpdateCursorAnchorInfo(CursorAnchorInfo) override in the APK.
        for (classDef in classes) {
            val hasOverride = classDef.methods.any { m ->
                m.name == METHOD_NAME &&
                    m.returnType == "V" &&
                    m.parameterTypes == PARAMS &&
                    m.implementation != null
            }
            if (!hasOverride) continue

            val mutableClass = mutableClassDefBy(classDef.type)
            val mutableMethod = mutableClass.methods.firstOrNull { m ->
                m.name == METHOD_NAME &&
                    m.returnType == "V" &&
                    m.parameterTypes == PARAMS &&
                    m.implementation != null
            } ?: continue

            val alreadyHooked = mutableMethod.implementation?.instructions?.any { insn ->
                insn is com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction &&
                    (insn.reference as? MethodReference)?.toString() == abi.reference
            } == true
            if (!alreadyHooked) {
                mutableMethod.addInstructions(0, invokeCall)
            }
            hookedCount++
        }

        // 2. If no class overrides onUpdateCursorAnchorInfo yet, synthesize one on any concrete
        //    direct subclass of android.inputmethodservice.InputMethodService.
        if (hookedCount == 0) {
            for (classDef in classes) {
                if (classDef.superclass != IMS_CLASS) continue
                val mutableClass = mutableClassDefBy(classDef.type)
                val alreadyDeclared = mutableClass.methods.any { m ->
                    m.name == METHOD_NAME && m.returnType == "V" && m.parameterTypes == PARAMS
                }
                if (alreadyDeclared) continue

                val overrideMethod = ImmutableMethod(
                    mutableClass.type,
                    METHOD_NAME,
                    listOf(ImmutableMethodParameter(CURSOR_ANCHOR_INFO_TYPE, null, null)),
                    "V",
                    AccessFlags.PUBLIC.value,
                    null,
                    null,
                    MutableMethodImplementation(2),
                ).toMutable()

                overrideMethod.addInstructions(
                    0,
                    """
                    $invokeCall
                    invoke-super {p0, p1}, $IMS_CLASS->$METHOD_NAME($CURSOR_ANCHOR_INFO_TYPE)V
                    return-void
                    """.trimIndent(),
                )
                mutableClass.methods.add(overrideMethod)
                hookedCount++
            }
        }
    }
}

private const val IMS_CLASS = "Landroid/inputmethodservice/InputMethodService;"
private const val CURSOR_ANCHOR_INFO_TYPE = "Landroid/view/inputmethod/CursorAnchorInfo;"
private const val METHOD_NAME = "onUpdateCursorAnchorInfo"
private val PARAMS = listOf(CURSOR_ANCHOR_INFO_TYPE)
