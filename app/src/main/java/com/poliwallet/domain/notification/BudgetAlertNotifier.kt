package com.poliwallet.domain.notification

import com.poliwallet.domain.model.BudgetAlert

/**
 * Contrato para mostrar alertas de presupuesto. La implementación (Android) vive fuera de
 * `domain/`; aquí no se importa nada del framework.
 */
interface BudgetAlertNotifier {

    /** `true` si el sistema permite notificar ahora (permiso concedido y canal no bloqueado). */
    fun canNotify(): Boolean

    /** Muestra la alerta. No hace nada si [canNotify] es `false`. */
    fun notify(alert: BudgetAlert)
}