package com.example.circuitwiringsimulator

import android.graphics.PointF

/**
 * نوع المكون الكهربائي في الدائرة
 */
enum class ComponentType {
    BATTERY,   // بطارية (مصدر طاقة)
    RESISTOR,  // مقاومة
    LED,       // لمبة LED
    SWITCH,    // مفتاح
    GROUND,    // تأريض
    WIRE       // سلك توصيل (نقطة على السلك)
}

/**
 * حالة المكون أثناء المحاكاة
 */
enum class ComponentState {
    OFF,   // غير نشط
    ON,    // نشط (يصله تيار)
    POWER  // مصدر طاقة (بطارية)
}

/**
 * عقدة اتصال (Terminal) على المكون للتوصيل بالأسلاك
 */
data class Terminal(
    val id: String,
    val position: PointF, // الموضع النسبي داخل المكون
    val connectedWireId: String? = null
)

/**
 * مكون كهربائي واحد في الدائرة
 */
data class CircuitComponent(
    val id: String,
    val type: ComponentType,
    var position: PointF,
    var size: PointF = PointF(60f, 60f),
    var state: ComponentState = ComponentState.OFF,
    var label: String = "",
    var rotation: Float = 0f,
    var terminals: List<Terminal> = emptyList(),
    var isSelected: Boolean = false,
    var switchOn: Boolean = false // للمفاتيح فقط
) {
    companion object {
        var counter = 0
        fun nextId(): String {
            counter++
            return "comp_$counter"
        }
    }
}

/**
 * سلك يربط بين نقطتين في الدائرة
 */
data class CircuitWire(
    val id: String,
    var start: PointF,
    var end: PointF,
    var isActive: Boolean = false,
    var connectedComponentId: String? = null
) {
    companion object {
        var counter = 0
        fun nextId(): String {
            counter++
            return "wire_$counter"
        }
    }
}

/**
 * بيانات الدائرة الكاملة للحفظ والتحميل
 */
data class CircuitData(
    val components: List<CircuitComponent> = emptyList(),
    val wires: List<CircuitWire> = emptyList(),
    val name: String = "دائرة غير محددة",
    val createdAt: Long = System.currentTimeMillis()
)
