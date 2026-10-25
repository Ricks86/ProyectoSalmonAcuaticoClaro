package com.example.aquacheck.viewmodel

import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.aquacheck.model.local.entities.AnswerStatus
import com.example.aquacheck.model.local.entities.ChecklistAnswer
import com.example.aquacheck.model.local.entities.ChecklistRecord
import com.example.aquacheck.model.local.entities.ChecklistType
import com.example.aquacheck.model.local.entities.ImmersionPlan
import com.example.aquacheck.model.local.entities.ImmersionStatus
import com.example.aquacheck.model.local.entities.TemplateItem
import com.example.aquacheck.model.repository.AquaCheckRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * ViewModel del Checklist Digital.
 *
 * Coordina el flujo de ejecución completo de un chequeo de seguridad Pre o Post inmersión:
 *
 * 1. Carga el [ImmersionPlan] y sus [TemplateItem]s a partir del `planId`.
 * 2. Inicializa el mapa de respuestas en memoria ([answers]) con un [DraftAnswer]
 *    por cada ítem de la plantilla.
 * 3. Recibe las actualizaciones del Supervisor ítem a ítem ([updateAnswer]).
 * 4. Al confirmar, persiste el [ChecklistRecord] y todos los [ChecklistAnswer]
 *    en Room, y actualiza el estado del plan.
 *
 * @param repository Fuente de datos.
 * @param planId Id del [ImmersionPlan] cuyo checklist se ejecutará.
 * @param checklistType Indica si es un chequeo [ChecklistType.PRE] o [ChecklistType.POST].
 * @param supervisorId Id del [User] Supervisor que conduce el chequeo.
 * @param diverId Id del [User] Buzo que será inspeccionado.
 */
class ChecklistViewModel(
    private val repository   : AquaCheckRepository,
    private val planId       : Int,
    private val checklistType: ChecklistType,
    private val supervisorId : Int,
    private val diverId      : Int
) : ViewModel() {

    // ─── Estado de carga ──────────────────────────────────────────────────────

    /** El plan de inmersión que se está chequeando. Null hasta que se carga desde la BD. */
    private val _plan = MutableStateFlow<ImmersionPlan?>(null)
    val plan: StateFlow<ImmersionPlan?> = _plan.asStateFlow()

    /** Ítems de la plantilla asociada al plan. Lista vacía si el plan no tiene plantilla. */
    private val _items = MutableStateFlow<List<TemplateItem>>(emptyList())
    val items: StateFlow<List<TemplateItem>> = _items.asStateFlow()

    // ─── Borrador de respuestas (en memoria) ──────────────────────────────────

    /**
     * Mapa mutable de respuestas en borrador, indexado por [TemplateItem.id].
     *
     * Usar un [MutableStateFlow] de un Map permite que la UI recomponga solo cuando
     * el mapa entero cambia. Cada entrada es un [DraftAnswer] que el Supervisor
     * va completando ítem por ítem antes de confirmar.
     */
    private val _answers = MutableStateFlow<Map<Int, DraftAnswer>>(emptyMap())
    val answers: StateFlow<Map<Int, DraftAnswer>> = _answers.asStateFlow()

    /** Señal de éxito tras confirmar el checklist. La UI navega al Dashboard al recibirla. */
    private val _checklistConfirmed = MutableStateFlow(false)
    val checklistConfirmed: StateFlow<Boolean> = _checklistConfirmed.asStateFlow()

    init {
        loadPlanAndItems()
    }

    // ─── Carga inicial ────────────────────────────────────────────────────────

    /**
     * Carga el plan y sus ítems desde Room. Si el plan tiene plantilla ([ImmersionPlan.templateId]),
     * obtiene sus [TemplateItem]s y construye el mapa inicial de borradores con estado vacío (`null`).
     *
     * Se ejecuta en `init {}` para que los datos estén listos en cuanto la UI se compone.
     */
    private fun loadPlanAndItems() {
        viewModelScope.launch {
            val loadedPlan = repository.immersionPlanDao.getById(planId) ?: return@launch
            _plan.value = loadedPlan

            // Respaldo de seguridad pedagógico: si el plan se creó sin plantilla explícita,
            // asignamos por defecto la plantilla 1 (Cosecha/Estándar) para garantizar preguntas activas.
            val templateId = loadedPlan.templateId ?: 1
            if (loadedPlan.templateId == null) {
                repository.immersionPlanDao.update(loadedPlan.copy(templateId = 1))
            }

            // Suscribirse al Flow de ítems y actualizar el estado cuando cambie.
            repository.templateItemDao.getByTemplateId(templateId).collect { loadedItems ->
                _items.value = loadedItems
                // Inicializar borradores solo si el mapa está vacío (evita resetear respuestas
                // ya ingresadas si la lista de ítems se actualiza).
                if (_answers.value.isEmpty()) {
                    _answers.value = loadedItems.associate { item ->
                        item.id to DraftAnswer(itemId = item.id)
                    }
                }
            }
        }
    }

    // ─── Acciones del Supervisor ──────────────────────────────────────────────

    /**
     * Actualiza la respuesta de un ítem específico en el borrador en memoria.
     *
     * Esta función NO escribe en la base de datos. El guardado ocurre al llamar a
     * [confirmChecklist]. Este diseño evita escrituras excesivas en Room mientras el
     * Supervisor navega por los ítems.
     *
     * @param itemId El [TemplateItem.id] cuya respuesta se actualiza.
     * @param status El nuevo veredicto del Supervisor para este ítem.
     */
    fun updateAnswer(itemId: Int, status: AnswerStatus) {
        _answers.value = _answers.value.toMutableMap().apply {
            this[itemId] = (this[itemId] ?: DraftAnswer(itemId)).copy(status = status)
        }
    }

    /**
     * Asocia un URI real obtenido mediante el Photo Picker nativo (PickVisualMedia)
     * a la respuesta en borrador del ítem evaluado.
     *
     * Recurso Nativo: El URI representa una referencia segura de lectura (content://)
     * concedida por el sistema operativo sin requerir permisos de almacenamiento en el manifiesto.
     *
     * @param itemId Identificador del [TemplateItem] que requiere la evidencia.
     * @param uri Cadena con el URI devuelto por el selector visual del sistema.
     */
    fun setPhotoUri(itemId: Int, uri: String) {
        _answers.value = _answers.value.toMutableMap().apply {
            val current = this[itemId] ?: DraftAnswer(itemId)
            this[itemId] = current.copy(
                mockImageUri = uri,
                photoBitmap  = null // Limpiar bitmap previo si se reemplaza por galería
            )
        }
    }

    /**
     * Asocia una captura fotográfica directa (Bitmap) obtenida mediante el contrato
     * TakePicturePreview nativo a la respuesta en borrador.
     *
     * Recurso Nativo: El Bitmap reside en memoria para renderizado instantáneo en la UI
     * mediante Compose y se persiste un identificador en Room [ChecklistAnswer.mockImageUri].
     *
     * @param itemId Identificador del [TemplateItem].
     * @param bitmap Imagen capturada en memoria por la cámara del dispositivo.
     */
    fun setPhotoBitmap(itemId: Int, bitmap: Bitmap) {
        _answers.value = _answers.value.toMutableMap().apply {
            val current = this[itemId] ?: DraftAnswer(itemId)
            this[itemId] = current.copy(
                mockImageUri = "camera_capture_${System.currentTimeMillis()}.jpg",
                photoBitmap  = bitmap
            )
        }
    }

    /**
     * Simula la adjunción de evidencia fotográfica para un ítem (retrocompatibilidad).
     *
     * @param itemId El [TemplateItem.id] al que se le adjunta la foto simulada.
     */
    fun attachMockPhoto(itemId: Int) {
        _answers.value = _answers.value.toMutableMap().apply {
            val current = this[itemId] ?: DraftAnswer(itemId)
            this[itemId] = current.copy(mockImageUri = "evidencia_item_$itemId.png")
        }
    }

    /**
     * Persiste el checklist completo en la base de datos y actualiza el estado del plan.
     *
     * Flujo de persistencia:
     * 1. Inserta un [ChecklistRecord] (el "encabezado" del chequeo) y obtiene su id.
     * 2. Transforma cada [DraftAnswer] en un [ChecklistAnswer] real usando el id del record.
     * 3. Inserta todos los [ChecklistAnswer] de una vez (transacción implícita de Room).
     * 4. Si el tipo es PRE, avanza el plan a [ImmersionStatus.EN_CURSO].
     *    Si el tipo es POST, lo marca como [ImmersionStatus.FINALIZADA].
     * 5. Emite la señal [checklistConfirmed] para que la UI navegue de vuelta.
     */
    fun confirmChecklist() {
        viewModelScope.launch {
            // 1. Crear el encabezado del registro
            val recordId = repository.checklistRecordDao.insert(
                ChecklistRecord(
                    immersionPlanId = planId,
                    diverId         = diverId,
                    supervisorId    = supervisorId,
                    type            = checklistType,
                    timestamp       = System.currentTimeMillis()
                )
            )

            // 2. y 3. Transformar borradores a entidades Room e insertar
            val finalAnswers = _answers.value.values.map { draft ->
                ChecklistAnswer(
                    recordId        = recordId.toInt(),
                    templateItemId  = draft.itemId,
                    status          = draft.status ?: AnswerStatus.OBSERVACION,
                    mockImageUri    = draft.mockImageUri
                )
            }
            repository.checklistAnswerDao.insertAll(finalAnswers)

            // 4. Actualizar estado del plan según el tipo de chequeo
            val nextStatus = when (checklistType) {
                ChecklistType.PRE  -> ImmersionStatus.EN_CURSO
                ChecklistType.POST -> ImmersionStatus.FINALIZADA
            }
            repository.immersionPlanDao.updateStatus(planId, nextStatus)

            // 5. Notificar a la UI
            _checklistConfirmed.value = true
        }
    }

    /** Reinicia la señal [checklistConfirmed] para detectar futuros eventos de confirmación. */
    fun onConfirmHandled() {
        _checklistConfirmed.value = false
    }

    // ─── Factory ─────────────────────────────────────────────────────────────

    /**
     * Fábrica que inyecta todos los parámetros del constructor, incluyendo el `planId`
     * y los ids de los participantes, que provienen de los argumentos de navegación.
     */
    class Factory(
        private val repository   : AquaCheckRepository,
        private val planId       : Int,
        private val checklistType: ChecklistType,
        private val supervisorId : Int,
        private val diverId      : Int
    ) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(ChecklistViewModel::class.java)) {
                @Suppress("UNCHECKED_CAST")
                return ChecklistViewModel(
                    repository, planId, checklistType, supervisorId, diverId
                ) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}

// ─── Modelo de borrador ───────────────────────────────────────────────────────

/**
 * Representación en memoria de la respuesta a un ítem de checklist mientras el
 * Supervisor la completa. No es una entidad Room; vive solo en el ViewModel.
 *
 * Se convierte en un [ChecklistAnswer] definitivo únicamente cuando el Supervisor
 * presiona "Firmar y Confirmar Checklist".
 *
 * @property itemId El [TemplateItem.id] al que pertenece esta respuesta.
 * @property status Veredicto actual. `null` indica que aún no se ha evaluado.
 * @property mockImageUri URI o ruta del archivo de evidencia fotográfica (otorgado por PhotoPicker o Cámara).
 * @property photoBitmap Miniatura en memoria capturada por cámara rápida (`TakePicturePreview`), si aplica.
 */
data class DraftAnswer(
    val itemId       : Int,
    val status       : AnswerStatus? = null,
    val mockImageUri : String?       = null,
    val photoBitmap  : Bitmap?       = null
)
