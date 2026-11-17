/**
 * app.js — AquaCheck Academia de Defensa
 * Lógica del cronómetro maestro, diagrama MVVM interactivo,
 * anatomía de Room, radiografía de módulos (A-E), recursos nativos,
 * modificaciones en vivo (10) y simulador de defensa oral (Flashcards 3D, Quiz y Cronómetro DSY1105).
 */

// ─── ESTADO GLOBAL ──────────────────────────────────────────────────────────

const AppState = {
  // Cronómetro Maestro (Sección 1)
  currentSection: 'timer',
  timerRunning: false,
  timerPaused: false,
  timerInterval: null,
  masterTimeRemaining: 900, // 15 min = 900 seg
  masterElapsed: 0,
  currentBlockIndex: 0,
  blockTimeRemaining: 0,
  blockElapsed: 0,

  // MVVM (Sección 2)
  selectedMvvmLayer: null,
  journeyStep: 0,
  journeyPlaying: false,
  journeyInterval: null,

  // Room (Sección 3)
  selectedEntity: null,
  selectedDaoPattern: null,

  // Módulos de Código (Sección 4 - Sprint Web 2)
  selectedModuleIndex: 0,
  selectedSnippetIndex: 0,

  // Recursos Nativos (Sección 5 - Sprint Web 2)
  selectedNativeIndex: 0,
  simulatedCapturedBitmap: null,
  simulatedSelectedUri: null,
  simulatedDate: "26/10/2026",
  simulatedTime: "08:30",

  // Modificaciones en Vivo (Sección 6 - Sprint Web 3)
  selectedLiveExerciseIndex: 0,

  // Simulador de Defensa Oral (Sección 7 - Sprint Web 3)
  simulatorTab: 'flashcards', // 'flashcards' | 'quiz' | 'timeline'
  activeFlashcardFilter: 'ALL',
  flippedCards: {},
  quizSelectedOptions: {}, // { qId: optionIndex }
  quizSubmitted: false,

  // Cronómetro Oficial DSY1105 (Sección 7 - Submódulo C)
  dsySecondsRemaining: 900,
  dsyRunning: false,
  dsyPaused: false,
  dsyInterval: null,
  dsyActivePhase: 1
};

// ─── INICIALIZACIÓN ──────────────────────────────────────────────────────────

document.addEventListener('DOMContentLoaded', () => {
  renderTimerSection();
  renderMvvmSection();
  renderRoomSection();
  renderModulesSection();
  renderNativesSection();
  renderLiveModSection();
  renderSimulatorSection();
  setupNavigation();
  initTimerState();
});

// ─── NAVEGACIÓN ENTRE SECCIONES ─────────────────────────────────────────────

function setupNavigation() {
  const navItems = document.querySelectorAll('.nav-item');
  navItems.forEach(item => {
    item.addEventListener('click', () => {
      const target = item.dataset.section;
      switchSection(target);
    });
  });
}

function switchSection(sectionId) {
  AppState.currentSection = sectionId;

  // Ocultar todas las secciones
  document.querySelectorAll('.section-panel').forEach(p => p.classList.remove('active'));
  document.querySelectorAll('.nav-item').forEach(n => n.classList.remove('active'));

  // Mostrar la seleccionada
  const panel = document.getElementById(`section-${sectionId}`);
  if (panel) panel.classList.add('active');
  const navItem = document.querySelector(`[data-section="${sectionId}"]`);
  if (navItem) navItem.classList.add('active');
}

// ─── SECCIÓN 1: CRONÓMETRO MAESTRO ──────────────────────────────────────────

function initTimerState() {
  AppState.blockTimeRemaining = window.DEFENSE_BLOCKS[0].duration;
  updateTimerDisplay();
  renderBlockCards();
}

function renderTimerSection() {
  const container = document.getElementById('timer-content');
  if (!container) return;
  container.innerHTML = `
    <!-- Cronómetro Maestro -->
    <div class="master-timer-card">
      <div class="master-timer-header">
        <span class="timer-badge">⏱ CRONÓMETRO MAESTRO</span>
        <span class="timer-subtitle">Defensa Oral — 15 minutos totales</span>
      </div>
      <div class="master-time-display" id="master-time-display">15:00</div>
      <div class="master-progress-bar">
        <div class="master-progress-fill" id="master-progress-fill" style="width: 100%"></div>
      </div>
      <div class="master-controls">
        <button class="btn-control btn-start" id="btn-start" onclick="startTimer()">▶ INICIAR</button>
        <button class="btn-control btn-pause" id="btn-pause" onclick="pauseTimer()" disabled>⏸ PAUSAR</button>
        <button class="btn-control btn-reset" id="btn-reset" onclick="resetTimer()">↺ RESET</button>
      </div>
    </div>

    <!-- Cronómetro de Bloque Actual -->
    <div class="block-timer-card" id="block-timer-card">
      <div class="block-timer-info">
        <span class="block-icon" id="block-icon">🌊</span>
        <div class="block-details">
          <span class="block-label" id="block-label">Bloque 1 de 6</span>
          <span class="block-title" id="block-title">Presentación del Proyecto</span>
        </div>
        <div class="block-time-display" id="block-time-display">2:00</div>
      </div>
      <div class="block-progress-bar">
        <div class="block-progress-fill" id="block-progress-fill" style="width: 100%"></div>
      </div>
      <div class="block-nav-controls">
        <button class="btn-block-nav" onclick="prevBlock()">◀ Anterior</button>
        <span class="block-counter" id="block-counter">1 / 6</span>
        <button class="btn-block-nav" onclick="nextBlock()">Siguiente ▶</button>
      </div>
    </div>

    <!-- Guía del Bloque Actual -->
    <div class="block-guide-card" id="block-guide-card">
      <div class="guide-header">
        <span class="guide-icon">📖</span>
        <span class="guide-label">Guía del Bloque Actual</span>
      </div>
      <div class="guide-content" id="guide-content"></div>
      <div class="guide-subsections">
        <div class="guide-subsection">
          <div class="guide-subsection-title">🖥️ Acciones en el Emulador</div>
          <ul class="guide-list" id="emulator-actions"></ul>
        </div>
        <div class="guide-subsection">
          <div class="guide-subsection-title">📁 Archivos a Abrir</div>
          <ul class="guide-list files" id="files-to-open"></ul>
        </div>
        <div class="guide-subsection defense-tips-section">
          <div class="guide-subsection-title">🛡️ Tips de Defensa</div>
          <ul class="guide-list tips" id="defense-tips"></ul>
        </div>
      </div>
    </div>

    <!-- Línea de Tiempo de Bloques -->
    <div class="blocks-timeline">
      <div class="timeline-header">📅 Línea de Tiempo — 6 Bloques de Defensa</div>
      <div class="blocks-grid" id="blocks-grid"></div>
    </div>
  `;
  renderBlockGuide(0);
  renderBlockCards();
}

function renderBlockCards() {
  const grid = document.getElementById('blocks-grid');
  if (!grid || !window.DEFENSE_BLOCKS) return;
  grid.innerHTML = window.DEFENSE_BLOCKS.map((block, idx) => `
    <div class="block-card ${idx === AppState.currentBlockIndex ? 'active' : ''} ${idx < AppState.currentBlockIndex ? 'done' : ''}"
         onclick="jumpToBlock(${idx})" style="--block-color: ${block.color}">
      <div class="bc-icon">${block.icon}</div>
      <div class="bc-label">${block.label}</div>
      <div class="bc-title">${block.title}</div>
      <div class="bc-duration">${Math.floor(block.duration / 60)}:${String(block.duration % 60).padStart(2, '0')}</div>
    </div>
  `).join('');
}

function renderBlockGuide(index) {
  const block = window.DEFENSE_BLOCKS[index];
  if (!block) return;

  const guideContent = document.getElementById('guide-content');
  const emulatorActions = document.getElementById('emulator-actions');
  const filesToOpen = document.getElementById('files-to-open');
  const defenseTips = document.getElementById('defense-tips');
  const blockIcon = document.getElementById('block-icon');
  const blockLabel = document.getElementById('block-label');
  const blockTitle = document.getElementById('block-title');
  const blockCounter = document.getElementById('block-counter');
  const blockTimerCard = document.getElementById('block-timer-card');

  if (blockIcon) blockIcon.textContent = block.icon;
  if (blockLabel) blockLabel.textContent = `${block.label} de 6`;
  if (blockTitle) blockTitle.textContent = block.title;
  if (blockCounter) blockCounter.textContent = `${index + 1} / 6`;
  if (blockTimerCard) blockTimerCard.style.setProperty('--current-block-color', block.color);

  if (guideContent) {
    guideContent.innerHTML = block.guide.split('\n').map(line =>
      line.startsWith('•') ? `<p class="guide-bullet">${line}</p>` :
      line.startsWith('Sprint') || line.startsWith('RBAC') ? `<p class="guide-strong">${line}</p>` :
      `<p>${line}</p>`
    ).join('');
  }

  if (emulatorActions) {
    emulatorActions.innerHTML = block.emulatorActions.map(a => `<li>${a}</li>`).join('');
  }

  if (filesToOpen) {
    filesToOpen.innerHTML = block.filesToOpen.map(f => `<li><code>${f.split('/').pop()}</code><span class="file-path">${f}</span></li>`).join('');
  }

  if (defenseTips) {
    defenseTips.innerHTML = block.defenseTips.map(t => `<li>${t}</li>`).join('');
  }
}

function updateTimerDisplay() {
  const masterEl = document.getElementById('master-time-display');
  const blockEl = document.getElementById('block-time-display');
  const masterFill = document.getElementById('master-progress-fill');
  const blockFill = document.getElementById('block-progress-fill');

  if (masterEl) {
    const m = Math.floor(AppState.masterTimeRemaining / 60);
    const s = AppState.masterTimeRemaining % 60;
    masterEl.textContent = `${String(m).padStart(2, '0')}:${String(s).padStart(2, '0')}`;

    if (AppState.masterTimeRemaining <= 60) masterEl.classList.add('danger');
    else if (AppState.masterTimeRemaining <= 180) masterEl.classList.add('warning');
    else { masterEl.classList.remove('danger', 'warning'); }
  }

  if (masterFill) {
    const pct = (AppState.masterTimeRemaining / 900) * 100;
    masterFill.style.width = `${pct}%`;
    masterFill.style.backgroundColor = pct > 30 ? '#F5991D' : '#E74C3C';
  }

  if (blockEl) {
    const block = window.DEFENSE_BLOCKS[AppState.currentBlockIndex];
    const bm = Math.floor(AppState.blockTimeRemaining / 60);
    const bs = AppState.blockTimeRemaining % 60;
    blockEl.textContent = `${String(bm).padStart(2, '0')}:${String(bs).padStart(2, '0')}`;
    if (AppState.blockTimeRemaining <= 15) blockEl.classList.add('danger');
    else blockEl.classList.remove('danger');
  }

  if (blockFill) {
    const block = window.DEFENSE_BLOCKS[AppState.currentBlockIndex];
    const pct = (AppState.blockTimeRemaining / block.duration) * 100;
    blockFill.style.width = `${pct}%`;
    const blockColor = window.DEFENSE_BLOCKS[AppState.currentBlockIndex].color;
    blockFill.style.backgroundColor = pct > 20 ? blockColor : '#E74C3C';
  }
}

function startTimer() {
  if (AppState.timerRunning) return;
  AppState.timerRunning = true;
  AppState.timerPaused = false;

  document.getElementById('btn-start').disabled = true;
  document.getElementById('btn-pause').disabled = false;

  AppState.timerInterval = setInterval(() => {
    if (AppState.masterTimeRemaining <= 0) {
      clearInterval(AppState.timerInterval);
      AppState.timerRunning = false;
      showTimeUpAlert();
      return;
    }

    AppState.masterTimeRemaining--;
    AppState.masterElapsed++;

    if (AppState.blockTimeRemaining > 0) {
      AppState.blockTimeRemaining--;
    } else if (AppState.currentBlockIndex < window.DEFENSE_BLOCKS.length - 1) {
      AppState.currentBlockIndex++;
      AppState.blockTimeRemaining = window.DEFENSE_BLOCKS[AppState.currentBlockIndex].duration - 1;
      renderBlockGuide(AppState.currentBlockIndex);
      renderBlockCards();
      showBlockTransition();
    }

    updateTimerDisplay();
  }, 1000);
}

function pauseTimer() {
  if (!AppState.timerRunning) return;
  if (!AppState.timerPaused) {
    clearInterval(AppState.timerInterval);
    AppState.timerPaused = true;
    AppState.timerRunning = false;
    document.getElementById('btn-start').disabled = false;
    document.getElementById('btn-start').textContent = '▶ REANUDAR';
    document.getElementById('btn-pause').disabled = true;
  }
}

function resetTimer() {
  clearInterval(AppState.timerInterval);
  AppState.timerRunning = false;
  AppState.timerPaused = false;
  AppState.masterTimeRemaining = 900;
  AppState.masterElapsed = 0;
  AppState.currentBlockIndex = 0;
  AppState.blockTimeRemaining = window.DEFENSE_BLOCKS[0].duration;

  document.getElementById('btn-start').disabled = false;
  document.getElementById('btn-start').textContent = '▶ INICIAR';
  document.getElementById('btn-pause').disabled = true;

  updateTimerDisplay();
  renderBlockGuide(0);
  renderBlockCards();
}

function jumpToBlock(index) {
  AppState.currentBlockIndex = index;
  AppState.blockTimeRemaining = window.DEFENSE_BLOCKS[index].duration;
  renderBlockGuide(index);
  renderBlockCards();
  updateTimerDisplay();
}

function nextBlock() {
  if (AppState.currentBlockIndex < window.DEFENSE_BLOCKS.length - 1) {
    jumpToBlock(AppState.currentBlockIndex + 1);
  }
}

function prevBlock() {
  if (AppState.currentBlockIndex > 0) {
    jumpToBlock(AppState.currentBlockIndex - 1);
  }
}

function showTimeUpAlert() {
  const alert = document.createElement('div');
  alert.className = 'time-up-alert';
  alert.innerHTML = `<div class="time-up-content">⏰ ¡TIEMPO AGOTADO!<br><small>15 minutos completados</small></div>`;
  document.body.appendChild(alert);
  setTimeout(() => alert.remove(), 4000);
}

function showBlockTransition() {
  const block = window.DEFENSE_BLOCKS[AppState.currentBlockIndex];
  const toast = document.createElement('div');
  toast.className = 'block-transition-toast';
  toast.innerHTML = `${block.icon} ${block.label}: ${block.title}`;
  document.body.appendChild(toast);
  setTimeout(() => toast.remove(), 3000);
}

// ─── SECCIÓN 2: DIAGRAMA MVVM ────────────────────────────────────────────────

function renderMvvmSection() {
  const container = document.getElementById('mvvm-content');
  if (!container || !window.MVVM_LAYERS) return;

  container.innerHTML = `
    <!-- Diagrama de capas -->
    <div class="mvvm-diagram-wrapper">
      <div class="mvvm-diagram-title">🏗️ Arquitectura MVVM + UDF — AquaCheck</div>
      <div class="mvvm-layers-stack" id="mvvm-layers-stack">
        ${window.MVVM_LAYERS.map((layer, idx) => `
          <div class="mvvm-layer-row ${idx < window.MVVM_LAYERS.length - 1 ? 'has-arrow' : ''}"
               onclick="selectMvvmLayer('${layer.id}')" id="layer-${layer.id}"
               style="--layer-color: ${layer.color}; --layer-border: ${layer.borderColor}">
            <div class="layer-label-col">
              <div class="layer-name">${layer.label}</div>
              <div class="layer-sublabel">${layer.sublabel}</div>
            </div>
            <div class="layer-files-preview">
              ${layer.files.slice(0, 3).map(f => `<span class="layer-file-chip">${f.name.split('+')[0].trim()}</span>`).join('')}
              ${layer.files.length > 3 ? `<span class="layer-file-chip more">+${layer.files.length - 3}</span>` : ''}
            </div>
          </div>
          ${idx < window.MVVM_LAYERS.length - 1 ? '<div class="mvvm-arrow">↕ eventos / estados</div>' : ''}
        `).join('')}
      </div>
    </div>

    <!-- Panel de detalle de capa -->
    <div class="mvvm-detail-panel" id="mvvm-detail-panel">
      <div class="detail-placeholder">
        <div class="placeholder-icon">👆</div>
        <div class="placeholder-text">Toca una capa del diagrama para ver su detalle</div>
      </div>
    </div>

    <!-- Viaje del dato -->
    <div class="data-journey-section">
      <div class="journey-header">
        <div class="journey-title">🚀 Simulación del Viaje del Dato</div>
        <div class="journey-subtitle">Desde "Guardar Plan" → SQLite → Recomposición de la UI</div>
        <div class="journey-controls">
          <button class="btn-journey" onclick="startJourney()">▶ AUTO-PLAY</button>
          <button class="btn-journey" onclick="prevJourneyStep()">◀</button>
          <span class="journey-step-counter" id="journey-counter">Paso 1 / ${window.DATA_JOURNEY_STEPS.length}</span>
          <button class="btn-journey" onclick="nextJourneyStep()">▶</button>
          <button class="btn-journey secondary" onclick="resetJourney()">↺ Reset</button>
        </div>
      </div>
      <div class="journey-steps-track" id="journey-steps-track">
        ${window.DATA_JOURNEY_STEPS.map((step, idx) => `
          <div class="journey-dot ${idx === 0 ? 'active' : ''}" onclick="goToJourneyStep(${idx})"
               title="Paso ${step.step}: ${step.title}"></div>
        `).join('<div class="journey-connector"></div>')}
      </div>
      <div class="journey-step-card" id="journey-step-card">
        ${renderJourneyStep(0)}
      </div>
    </div>
  `;
}

function selectMvvmLayer(layerId) {
  const layer = window.MVVM_LAYERS.find(l => l.id === layerId);
  if (!layer) return;

  document.querySelectorAll('.mvvm-layer-row').forEach(r => r.classList.remove('selected'));
  const layerEl = document.getElementById(`layer-${layerId}`);
  if (layerEl) layerEl.classList.add('selected');

  const panel = document.getElementById('mvvm-detail-panel');
  if (!panel) return;

  panel.innerHTML = `
    <div class="detail-content" style="--detail-color: ${layer.color}; --detail-border: ${layer.borderColor}">
      <div class="detail-header">
        <div class="detail-title">${layer.label}</div>
        <div class="detail-sublabel">${layer.sublabel}</div>
      </div>
      <div class="detail-description">${layer.description}</div>
      <div class="detail-principle">💡 ${layer.principle}</div>
      <div class="detail-files-section">
        <div class="detail-section-title">📁 Archivos de este componente</div>
        <div class="detail-files-list">
          ${layer.files.map(f => `
            <div class="detail-file-item">
              <span class="detail-file-name">${f.name}</span>
              <span class="detail-file-desc">${f.desc}</span>
            </div>
          `).join('')}
        </div>
      </div>
      ${layer.codeSnippet ? `
      <div class="detail-code-section">
        <div class="detail-section-title">💻 Snippet de Código Real</div>
        <div class="code-block darcula"><pre><code>${escapeHtml(layer.codeSnippet)}</code></pre></div>
      </div>` : ''}
    </div>
  `;
}

function renderJourneyStep(index) {
  const step = window.DATA_JOURNEY_STEPS[index];
  if (!step) return '';
  return `
    <div class="journey-step-inner">
      <div class="journey-step-header">
        <span class="journey-layer-badge layer-badge-${step.layer.toLowerCase().replace('/','')}">${step.layer}</span>
        <span class="journey-step-num">Paso ${step.step} de ${window.DATA_JOURNEY_STEPS.length}</span>
      </div>
      <div class="journey-step-title">${step.title}</div>
      <div class="code-block darcula journey-code"><pre><code>${escapeHtml(step.code)}</code></pre></div>
      <div class="journey-explanation">💡 ${step.explanation}</div>
    </div>
  `;
}

function goToJourneyStep(index) {
  AppState.journeyStep = index;
  updateJourneyDisplay();
}

function nextJourneyStep() {
  if (AppState.journeyStep < window.DATA_JOURNEY_STEPS.length - 1) {
    AppState.journeyStep++;
    updateJourneyDisplay();
  }
}

function prevJourneyStep() {
  if (AppState.journeyStep > 0) {
    AppState.journeyStep--;
    updateJourneyDisplay();
  }
}

function updateJourneyDisplay() {
  const card = document.getElementById('journey-step-card');
  const counter = document.getElementById('journey-counter');
  const dots = document.querySelectorAll('.journey-dot');

  if (card) {
    card.style.opacity = '0';
    setTimeout(() => {
      card.innerHTML = renderJourneyStep(AppState.journeyStep);
      card.style.opacity = '1';
    }, 150);
  }

  if (counter) counter.textContent = `Paso ${AppState.journeyStep + 1} / ${window.DATA_JOURNEY_STEPS.length}`;

  dots.forEach((dot, idx) => {
    dot.classList.toggle('active', idx === AppState.journeyStep);
    dot.classList.toggle('done', idx < AppState.journeyStep);
  });
}

function startJourney() {
  if (AppState.journeyPlaying) {
    clearInterval(AppState.journeyInterval);
    AppState.journeyPlaying = false;
    return;
  }
  AppState.journeyPlaying = true;
  AppState.journeyInterval = setInterval(() => {
    if (AppState.journeyStep >= window.DATA_JOURNEY_STEPS.length - 1) {
      clearInterval(AppState.journeyInterval);
      AppState.journeyPlaying = false;
      return;
    }
    AppState.journeyStep++;
    updateJourneyDisplay();
  }, 3000);
}

function resetJourney() {
  clearInterval(AppState.journeyInterval);
  AppState.journeyPlaying = false;
  AppState.journeyStep = 0;
  updateJourneyDisplay();
}

// ─── SECCIÓN 3: ANATOMÍA ROOM ────────────────────────────────────────────────

function renderRoomSection() {
  const container = document.getElementById('room-content');
  if (!container || !window.ROOM_ENTITIES) return;

  container.innerHTML = `
    <!-- Entidades -->
    <div class="room-entities-section">
      <div class="room-section-title">🗄️ Las 6 Entidades de AquaCheck</div>
      <div class="entities-grid" id="entities-grid">
        ${window.ROOM_ENTITIES.map((entity, idx) => `
          <div class="entity-card" onclick="selectEntity(${idx})" id="entity-card-${idx}"
               style="--entity-color: ${entity.color}">
            <div class="entity-emoji">${entity.emoji}</div>
            <div class="entity-name">${entity.name}</div>
            <div class="entity-table">@Entity("${entity.table}")</div>
            <div class="entity-field-count">${entity.fields.length} campos</div>
          </div>
        `).join('')}
      </div>
    </div>

    <!-- Detalle de entidad -->
    <div class="entity-detail-panel" id="entity-detail-panel">
      <div class="detail-placeholder">
        <div class="placeholder-icon">👆</div>
        <div class="placeholder-text">Toca una entidad para ver sus campos y relaciones</div>
      </div>
    </div>

    <!-- Patrones DAO -->
    <div class="dao-patterns-section">
      <div class="room-section-title">📡 Patrones DAO: Flow vs suspend fun</div>
      <div class="dao-patterns-grid">
        ${window.DAO_PATTERNS.map((p, idx) => `
          <div class="dao-pattern-card" style="--dao-color: ${p.color}">
            <div class="dao-pattern-icon">${p.icon}</div>
            <div class="dao-pattern-name">${p.name}</div>
            <div class="dao-pattern-desc">${p.description}</div>
            <div class="code-block darcula dao-code"><pre><code>${escapeHtml(p.example)}</code></pre></div>
          </div>
        `).join('')}
      </div>
    </div>

    <!-- Operador combine -->
    <div class="combine-section">
      <div class="room-section-title">⚡ ${window.COMBINE_EXPLANATION.title}</div>
      <div class="combine-subtitle">${window.COMBINE_EXPLANATION.subtitle}</div>
      <div class="combine-flows-diagram">
        <div class="combine-flows-grid">
          ${window.COMBINE_EXPLANATION.flows.map(f => `
            <div class="combine-flow-box">
              <div class="flow-label">${f.label}</div>
              <div class="flow-type">${f.type}</div>
              <div class="flow-origin">📍 ${f.origin}</div>
            </div>
          `).join('<div class="combine-plus">+</div>')}
        </div>
        <div class="combine-arrow-down">↓ combine{} lambda ejecuta cuando CUALQUIER flow emite</div>
        <div class="combine-output">
          <div class="combine-output-label">StateFlow&lt;List&lt;HistoryEntry&gt;&gt;</div>
          <div class="combine-output-desc">Lista filtrada, reactiva, 100% en RAM, cero SQL adicional</div>
        </div>
      </div>
      <div class="code-block darcula combine-code"><pre><code>${escapeHtml(window.COMBINE_EXPLANATION.code)}</code></pre></div>
    </div>

    <!-- Singleton pattern -->
    <div class="singleton-section">
      <div class="room-section-title">🔒 Patrón Singleton Thread-Safe — AquaCheckDatabase</div>
      <div class="singleton-explanation">
        <div class="singleton-box">
          <div class="singleton-icon">@Volatile</div>
          <div class="singleton-desc">La variable INSTANCE es visible inmediatamente para todos los hilos (no hay cache local por hilo). Garantiza visibilidad sin bloqueo.</div>
        </div>
        <div class="singleton-arrow">+</div>
        <div class="singleton-box">
          <div class="singleton-icon">synchronized(this)</div>
          <div class="singleton-desc">Solo 1 hilo entra al bloque a la vez. Si 2 hilos llegan simultáneamente, el segundo espera. Previene doble inicialización.</div>
        </div>
        <div class="singleton-arrow">+</div>
        <div class="singleton-box">
          <div class="singleton-icon">?: (Elvis Operator)</div>
          <div class="singleton-desc">Si INSTANCE no es null, retorna inmediatamente sin entrar al synchronized. Minimiza el contention de bloqueo en el happy path.</div>
        </div>
      </div>
    </div>
  `;
}

function selectEntity(index) {
  const entity = window.ROOM_ENTITIES[index];
  if (!entity) return;

  document.querySelectorAll('.entity-card').forEach(c => c.classList.remove('selected'));
  const entityCard = document.getElementById(`entity-card-${index}`);
  if (entityCard) entityCard.classList.add('selected');

  const panel = document.getElementById('entity-detail-panel');
  if (!panel) return;

  panel.innerHTML = `
    <div class="entity-detail-content" style="--entity-color: ${entity.color}">
      <div class="entity-detail-header">
        <span class="entity-detail-emoji">${entity.emoji}</span>
        <div>
          <div class="entity-detail-name">${entity.name}</div>
          <div class="entity-detail-table">tabla: "${entity.table}"</div>
        </div>
      </div>
      <div class="entity-fields-list">
        ${entity.fields.map(f => `
          <div class="entity-field-row ${f.isPK ? 'pk-field' : ''}">
            <span class="field-name">${f.name}</span>
            <span class="field-desc">${f.desc}</span>
          </div>
        `).join('')}
      </div>
      <div class="entity-fk-section">
        <div class="entity-fk-label">🔗 Relaciones FK:</div>
        <div class="entity-fk-value">${entity.fkRelations}</div>
      </div>
      ${entity.enums ? `
      <div class="entity-enums-section">
        <div class="entity-enums-label">📋 Valores del Enum:</div>
        <div class="entity-enums-grid">
          ${entity.enums.map(e => `<span class="enum-chip">${e}</span>`).join('')}
        </div>
      </div>` : ''}
      ${entity.extensions ? `
      <div class="entity-ext-section">
        <div class="entity-ext-label">🔧 Funciones de Extensión:</div>
        ${entity.extensions.map(e => `<div class="entity-ext-item"><code>${e}</code></div>`).join('')}
      </div>` : ''}
    </div>
  `;
}

// ─── SECCIÓN 4: RADIOGRAFÍA DEL CÓDIGO POR MÓDULOS (SPRINT WEB 2) ───────────

function renderModulesSection() {
  const container = document.getElementById('modules-content');
  if (!container || !window.CODE_MODULES) return;

  container.innerHTML = `
    <div class="modules-explorer-wrapper">
      <div class="modules-header">
        <div class="modules-title">📂 Radiografía del Código por Módulos (View + ViewModel)</div>
        <div class="modules-subtitle">Explora los 5 flujos estructurales de AquaCheck con explicaciones pedagógicas línea por línea</div>
      </div>

      <!-- Selector de Pestañas de Módulos (A - E) -->
      <div class="modules-tab-bar">
        ${window.CODE_MODULES.map((mod, idx) => `
          <button class="module-tab-btn ${idx === AppState.selectedModuleIndex ? 'active' : ''}" 
                  onclick="selectCodeModule(${idx})" id="mod-tab-${idx}"
                  style="--mod-accent: ${mod.color}">
            <span class="mod-letter">${mod.letter}</span>
            <span class="mod-tab-title">${mod.title.split('—')[0].replace('Módulo ', '').trim()}</span>
          </button>
        `).join('')}
      </div>

      <!-- Panel Activo de Módulo -->
      <div class="module-body-panel" id="module-body-panel">
        ${renderModuleDetail(AppState.selectedModuleIndex)}
      </div>
    </div>
  `;
}

function selectCodeModule(index) {
  AppState.selectedModuleIndex = index;
  AppState.selectedSnippetIndex = 0;

  document.querySelectorAll('.module-tab-btn').forEach((btn, idx) => {
    btn.classList.toggle('active', idx === index);
  });

  const panel = document.getElementById('module-body-panel');
  if (panel) {
    panel.style.opacity = '0';
    setTimeout(() => {
      panel.innerHTML = renderModuleDetail(index);
      panel.style.opacity = '1';
    }, 150);
  }
}

function renderModuleDetail(index) {
  const mod = window.CODE_MODULES[index];
  if (!mod) return '';

  return `
    <div class="module-content-card" style="--mod-theme: ${mod.color}">
      <!-- Cabecera del Módulo -->
      <div class="module-card-header">
        <div class="module-badge-row">
          <span class="module-chip-letter">Módulo ${mod.letter}</span>
          <span class="module-tag">${mod.badge}</span>
        </div>
        <h2 class="module-headline">${mod.title}</h2>
        <div class="module-subheadline">${mod.subtitle}</div>
        <p class="module-summary">${mod.summary}</p>
      </div>

      <!-- Archivos Involucrados -->
      <div class="module-files-bar">
        <span class="files-bar-label">📁 Archivos Clave:</span>
        <div class="files-chips-list">
          ${mod.files.map(f => `<span class="file-code-tag"><code>${f.split('/').pop()}</code></span>`).join('')}
        </div>
      </div>

      <!-- Puntos de Profundización Pedagógica (Deep Dive) -->
      <div class="module-deepdive-grid">
        ${mod.deepDivePoints.map(point => `
          <div class="deepdive-box">
            <h4 class="deepdive-title">💡 ${point.topic}</h4>
            <p class="deepdive-desc">${point.explanation}</p>
          </div>
        `).join('')}
      </div>

      <!-- Explorador de Código Línea por Línea -->
      <div class="code-breakdowns-section">
        <div class="breakdown-header">
          <span class="breakdown-icon">💻</span>
          <span class="breakdown-title">Código Kotlin Real y Explicación Línea por Línea</span>
        </div>

        ${mod.codeBreakdowns.map((bd, bIdx) => `
          <div class="code-breakdown-card">
            <div class="cb-card-title">${bd.title}</div>
            <div class="cb-card-file">📍 <code>${bd.file}</code></div>
            
            <div class="code-block darcula annotated-code">
              <pre><code>${escapeHtml(bd.code)}</code></pre>
            </div>

            <div class="lines-explanation-container">
              <div class="lexp-header">🔍 Desglose para la Defensa Oral:</div>
              <div class="lexp-list">
                ${bd.linesExplanation.map(line => `
                  <div class="lexp-item">
                    <span class="lexp-badge">Líneas ${line.lines}</span>
                    <span class="lexp-text">${line.desc}</span>
                  </div>
                `).join('')}
              </div>
            </div>
          </div>
        `).join('')}
      </div>

      <!-- Pregunta de Defensa y Respuesta de Impacto -->
      ${mod.defenseQuestions && mod.defenseQuestions.length > 0 ? `
      <div class="module-defense-box">
        <div class="mdefense-header">🛡️ Pregunta de Defensa Típica del Profesor:</div>
        <div class="mdefense-q">"${mod.defenseQuestions[0].q}"</div>
        <div class="mdefense-a-title">Respuesta de Impacto Recomendada:</div>
        <div class="mdefense-a">${mod.defenseQuestions[0].a}</div>
      </div>` : ''}
    </div>
  `;
}

// ─── SECCIÓN 5: RECURSOS NATIVOS DE ANDROID (CLASE 11) ──────────────────────

function renderNativesSection() {
  const container = document.getElementById('natives-content');
  if (!container || !window.NATIVE_RESOURCES) return;

  const data = window.NATIVE_RESOURCES;

  container.innerHTML = `
    <div class="natives-section-wrapper">
      <div class="natives-header">
        <div class="natives-title">📱 ${data.title}</div>
        <div class="natives-subtitle">${data.subtitle}</div>
        <div class="rubric-chips-row">
          ${data.rubricIndicators.map(ind => `
            <div class="rubric-chip">
              <span class="rchip-code">${ind.code}</span>
              <span class="rchip-desc">${ind.desc}</span>
            </div>
          `).join('')}
        </div>
      </div>

      <!-- Tarjetas de los 3 Recursos Nativos -->
      <div class="natives-cards-grid">
        ${data.resources.map((res, idx) => `
          <div class="native-resource-card ${idx === AppState.selectedNativeIndex ? 'active' : ''}"
               onclick="selectNativeResource(${idx})" id="native-card-${idx}">
            <div class="nres-icon">${res.icon}</div>
            <div class="nres-name">${res.name}</div>
            <div class="nres-contract"><code>${res.contract.split('(')[0]}</code></div>
            <div class="nres-perm-badge" style="background: rgba(46,204,113,0.15); color: ${res.badgeColor}; border: 1px solid ${res.badgeColor}">
              🛡️ ${res.manifestPermission.split('(')[0].trim()}
            </div>
          </div>
        `).join('')}
      </div>

      <!-- Panel Interactivo del Recurso Seleccionado -->
      <div class="native-detail-panel" id="native-detail-panel">
        ${renderNativeDetail(AppState.selectedNativeIndex)}
      </div>

      <!-- Simulador de Hardware y Contratos Nativos -->
      <div class="native-simulator-card">
        <div class="sim-header">
          <div class="sim-title">🎮 Laboratorio Interactivo: Prueba los Contratos Nativos</div>
          <div class="sim-subtitle">Simula el ciclo completo: Evento UI → Intent del Sistema → Retorno al ViewModel sin permisos intrusivos</div>
        </div>

        <div class="sim-buttons-row">
          <button class="btn-sim camera-sim" onclick="simulateCameraLaunch()">
            📸 Simular TakePicturePreview()
          </button>
          <button class="btn-sim gallery-sim" onclick="simulateGalleryLaunch()">
            🖼️ Simular PickVisualMedia()
          </button>
          <button class="btn-sim calendar-sim" onclick="simulateCalendarLaunch()">
            📅 Simular DatePickerDialog en UTC
          </button>
        </div>

        <!-- Área de Resultados de la Simulación -->
        <div class="sim-output-box" id="sim-output-box">
          <div class="sim-output-placeholder">
            Presiona un botón superior para simular la respuesta de AndroidX ActivityResult
          </div>
        </div>
      </div>

      <!-- Matriz Comparativa: AquaCheck vs Librerías Pesadas -->
      <div class="natives-matrix-card">
        <div class="matrix-title">📊 Matriz Técnica: Arquitectura Nativa vs Soluciones Legadas / Invasivas</div>
        <div class="matrix-table-wrapper">
          <table class="matrix-table">
            <thead>
              <tr>
                <th>Dimensión / Requerimiento</th>
                <th>Enfoque AquaCheck (Nativo)</th>
                <th>Enfoque Convencional / Legado</th>
                <th>Impacto en Evaluación</th>
              </tr>
            </thead>
            <tbody>
              ${data.comparisonMatrix.map(row => `
                <tr>
                  <td class="m-feature"><strong>${row.feature}</strong></td>
                  <td class="m-aqua">✅ ${row.aquacheckWay}</td>
                  <td class="m-legacy">⚠️ ${row.legacyWay}</td>
                  <td class="m-impact">🎯 ${row.evalImpact}</td>
                </tr>
              `).join('')}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  `;
}

function selectNativeResource(index) {
  AppState.selectedNativeIndex = index;
  document.querySelectorAll('.native-resource-card').forEach((card, idx) => {
    card.classList.toggle('active', idx === index);
  });

  const panel = document.getElementById('native-detail-panel');
  if (panel) {
    panel.style.opacity = '0';
    setTimeout(() => {
      panel.innerHTML = renderNativeDetail(index);
      panel.style.opacity = '1';
    }, 150);
  }
}

function renderNativeDetail(index) {
  const res = window.NATIVE_RESOURCES.resources[index];
  if (!res) return '';

  return `
    <div class="nres-detail-box" style="--nres-color: ${res.badgeColor}">
      <div class="nres-box-header">
        <span class="nres-big-icon">${res.icon}</span>
        <div>
          <h3 class="nres-box-title">${res.name}</h3>
          <div class="nres-box-contract">Contrato: <code>${res.contract}</code></div>
          <div class="nres-box-location">Ubicación: <code>${res.location}</code></div>
        </div>
      </div>

      <div class="nres-box-desc">${res.whatItDoes}</div>

      <div class="nres-two-col">
        <div class="nres-col">
          <div class="ncol-title">⚙️ Ciclo de Ejecución:</div>
          <div class="ncol-body">${res.howItWorks.split('\n').map(l => `<p>${l}</p>`).join('')}</div>
        </div>
        <div class="nres-col">
          <div class="ncol-title">🚀 Ventajas Arquitectónicas:</div>
          <ul class="ncol-list">
            ${res.advantages.map(a => `<li>${a}</li>`).join('')}
          </ul>
        </div>
      </div>

      <div class="nres-code-wrapper">
        <div class="nres-code-label">💻 Fragmento Oficial en Compose:</div>
        <div class="code-block darcula"><pre><code>${escapeHtml(res.codeSnippet)}</code></pre></div>
      </div>
    </div>
  `;
}

// ─── SIMULACIONES INTERACTIVAS DE HARDWARE ───────────────────────────────────

function simulateCameraLaunch() {
  const box = document.getElementById('sim-output-box');
  if (!box) return;

  box.innerHTML = `
    <div class="sim-result-card">
      <div class="sim-stage-label">1. Disparo de Intent Implícito:</div>
      <div class="sim-intent-log">ACTION_IMAGE_CAPTURE lanzado por TakePicturePreview() sin permiso CAMERA</div>
      <div class="sim-stage-label">2. Respuesta del Sistema Operativo:</div>
      <div class="sim-photo-preview">
        <div class="photo-mockup">
          <span class="photo-icon">🐟</span>
          <span class="photo-caption">Evidencia Submarina (Jaula 12 - Malla Lobera Ok)</span>
          <span class="photo-badge">Bitmap en memoria: 320x240 px (0 bytes en disco)</span>
        </div>
      </div>
      <div class="sim-stage-label">3. Conexión con ChecklistViewModel:</div>
      <div class="sim-code-log">viewModel.setPhotoBitmap(itemId = 3, capturedBitmap) ➔ updateDraft() ejecutado</div>
    </div>
  `;
}

function simulateGalleryLaunch() {
  const box = document.getElementById('sim-output-box');
  if (!box) return;

  box.innerHTML = `
    <div class="sim-result-card">
      <div class="sim-stage-label">1. Disparo de Photo Picker Seguro:</div>
      <div class="sim-intent-log">PickVisualMedia(ImageOnly) ➔ Diálogo de Google Play Services desplegado</div>
      <div class="sim-stage-label">2. Imagen Seleccionada por el Supervisor:</div>
      <div class="sim-photo-preview">
        <div class="photo-mockup gallery-style">
          <span class="photo-icon">🌊</span>
          <span class="photo-caption">inspeccion_fondo_redes_2026.jpg</span>
          <span class="photo-badge">URI segura: content://media/picker/0/com.android.providers.media.photopicker/1024</span>
        </div>
      </div>
      <div class="sim-stage-label">3. Conexión con ChecklistViewModel:</div>
      <div class="sim-code-log">viewModel.setPhotoUri(itemId = 5, uriString) ➔ Persistida en ChecklistAnswer.mockImageUri</div>
    </div>
  `;
}

function simulateCalendarLaunch() {
  const box = document.getElementById('sim-output-box');
  if (!box) return;

  box.innerHTML = `
    <div class="sim-result-card">
      <div class="sim-stage-label">1. Apertura de DatePickerDialog Material 3:</div>
      <div class="sim-intent-log">rememberDatePickerState() activo ➔ Seleccionado: 26 de Octubre de 2026</div>
      <div class="sim-stage-label">2. Formateo Seguro en UTC (Evita Desugaring de LocalDate):</div>
      <div class="sim-calendar-display">
        <div class="cal-badge">Fecha: 26/10/2026</div>
        <div class="cal-badge">Hora: 08:30 hrs</div>
        <div class="cal-badge timezone">TimeZone: UTC (Compatible API 24+)</div>
      </div>
      <div class="sim-stage-label">3. Conexión con PlannerViewModel:</div>
      <div class="sim-code-log">updateFormState(formState.copy(selectedDate = "26/10/2026", selectedTime = "08:30"))</div>
    </div>
  `;
}

// ─── SECCIÓN 6: MODIFICACIONES EN VIVO (10 EJERCICIOS) — SPRINT WEB 3 ───────

function renderLiveModSection() {
  const container = document.getElementById('livemod-content');
  if (!container || !window.LIVE_MODIFICATIONS_EXERCISES) return;

  const exercises = window.LIVE_MODIFICATIONS_EXERCISES;

  container.innerHTML = `
    <div class="livemod-wrapper">
      <div class="livemod-header">
        <div class="livemod-title">🛠️ Entrenador de Modificaciones en Vivo (10 Casos Reales)</div>
        <div class="livemod-subtitle">
          En los últimos 3 minutos de tu examen, el docente te pedirá un cambio puntual. Domina el archivo exacto, la línea de código y el guion técnico mientras compilas.
        </div>
      </div>

      <!-- Menú de Selección de Ejercicios -->
      <div class="livemod-layout">
        <div class="livemod-sidebar">
          <div class="sidebar-title">📋 10 Desafíos Probables</div>
          <div class="exercises-nav-list">
            ${exercises.map((ex, idx) => `
              <div class="ex-nav-item ${idx === AppState.selectedLiveExerciseIndex ? 'active' : ''}"
                   onclick="selectLiveExercise(${idx})" id="ex-nav-${idx}">
                <div class="ex-nav-badge">${ex.category}</div>
                <div class="ex-nav-title">${ex.title}</div>
                <div class="ex-nav-diff">⏱️ ${ex.difficulty}</div>
              </div>
            `).join('')}
          </div>
        </div>

        <!-- Área de Detalle del Ejercicio Seleccionado -->
        <div class="livemod-detail-area" id="livemod-detail-area">
          ${renderLiveExerciseDetail(AppState.selectedLiveExerciseIndex)}
        </div>
      </div>
    </div>
  `;
}

function selectLiveExercise(index) {
  AppState.selectedLiveExerciseIndex = index;
  document.querySelectorAll('.ex-nav-item').forEach((item, idx) => {
    item.classList.toggle('active', idx === index);
  });

  const area = document.getElementById('livemod-detail-area');
  if (area) {
    area.style.opacity = '0';
    setTimeout(() => {
      area.innerHTML = renderLiveExerciseDetail(index);
      area.style.opacity = '1';
    }, 120);
  }
}

function renderLiveExerciseDetail(index) {
  const ex = window.LIVE_MODIFICATIONS_EXERCISES[index];
  if (!ex) return '';

  return `
    <div class="ex-detail-card">
      <!-- Enunciado del Docente -->
      <div class="ex-prompt-box">
        <div class="prompt-badge">👨‍🏫 ENUNCIADO DEL DOCENTE EN VIVO:</div>
        <div class="prompt-text">${ex.teacherPrompt}</div>
      </div>

      <!-- Metadatos de Ubicación Rápida -->
      <div class="ex-metadata-row">
        <div class="meta-item">
          <span class="meta-label">📁 Archivo:</span>
          <span class="meta-val"><code>${ex.file.split('/').pop()}</code></span>
        </div>
        <div class="meta-item">
          <span class="meta-label">📍 Ubicación:</span>
          <span class="meta-val"><code>${ex.targetLocation}</code></span>
        </div>
        <div class="meta-item">
          <span class="meta-label">🎯 Línea Exacta:</span>
          <span class="meta-val highlight">${ex.exactLine}</span>
        </div>
        <div class="meta-item">
          <span class="meta-label">⏱️ Tiempo Límite:</span>
          <span class="meta-val">${ex.difficulty}</span>
        </div>
      </div>

      <!-- Comparador Visual Diff (Antes vs. Después) -->
      <div class="ex-diff-section">
        <div class="diff-header-bar">
          <div class="diff-title">🔍 Comparador de Código (Antes vs. Después)</div>
          <button class="btn-copy-code" onclick="copyLiveExerciseCode(${index})">
            📋 Copiar Código Nuevo
          </button>
        </div>

        <div class="diff-split-view">
          <div class="diff-col before-col">
            <div class="diff-col-tag tag-remove">🔴 CÓDIGO ORIGINAL (Antes)</div>
            <div class="code-block darcula diff-code"><pre><code>${escapeHtml(ex.codeBefore)}</code></pre></div>
          </div>
          <div class="diff-col after-col">
            <div class="diff-col-tag tag-add">🟢 CÓDIGO MODIFICADO (Después)</div>
            <div class="code-block darcula diff-code"><pre><code>${escapeHtml(ex.codeAfter)}</code></pre></div>
          </div>
        </div>
      </div>

      <!-- Guion de Defensa para los 20 segundos de Compilación -->
      <div class="ex-defense-script-box">
        <div class="script-badge">🎙️ QUÉ DECIR MIENTRAS COMPILAS CON GRADLE (20 Segundos):</div>
        <div class="script-body">${ex.defenseScript}</div>
      </div>
    </div>
  `;
}

function copyLiveExerciseCode(index) {
  const ex = window.LIVE_MODIFICATIONS_EXERCISES[index];
  if (!ex) return;
  navigator.clipboard.writeText(ex.codeAfter).then(() => {
    showToast("✅ ¡Código modificado copiado al portapapeles!");
  }).catch(() => {
    alert("Código copiado.");
  });
}

// ─── SECCIÓN 7: SIMULADOR DE DEFENSA ORAL Y QUIZ (SPRINT WEB 3) ──────────────

function renderSimulatorSection() {
  const container = document.getElementById('simulator-content');
  if (!container) return;

  container.innerHTML = `
    <div class="simulator-wrapper">
      <div class="simulator-header">
        <div class="simulator-title">🎓 Simulador de Defensa Oral y Evaluación EP3</div>
        <div class="simulator-subtitle">
          Entrena las 3 fases clave para asegurar el 100% de la rúbrica ("Muy buen desempeño", 32% de la nota final).
        </div>
      </div>

      <!-- Pestañas internas del Simulador -->
      <div class="sim-tab-nav">
        <button class="sim-tab-btn ${AppState.simulatorTab === 'flashcards' ? 'active' : ''}" 
                data-subtab="flashcards" onclick="switchSimulatorSubtab('flashcards')">
          🎴 Flashcards 3D de Rúbrica (12)
        </button>
        <button class="sim-tab-btn ${AppState.simulatorTab === 'quiz' ? 'active' : ''}" 
                data-subtab="quiz" onclick="switchSimulatorSubtab('quiz')">
          📝 Quiz Interrogatorio (10 Casos)
        </button>
        <button class="sim-tab-btn ${AppState.simulatorTab === 'timeline' ? 'active' : ''}" 
                data-subtab="timeline" onclick="switchSimulatorSubtab('timeline')">
          ⏱️ Cronómetro Oficial DSY1105
        </button>
      </div>

      <!-- Contenedor dinámico de la subpestaña activa -->
      <div class="sim-subtab-container" id="sim-subtab-container">
        ${renderSimulatorSubtabContent()}
      </div>
    </div>
  `;
}

function switchSimulatorSubtab(tabName) {
  AppState.simulatorTab = tabName;
  document.querySelectorAll('.sim-tab-btn').forEach(btn => {
    btn.classList.toggle('active', btn.getAttribute('data-subtab') === tabName);
  });

  const container = document.getElementById('sim-subtab-container');
  if (container) {
    container.innerHTML = renderSimulatorSubtabContent();
  }
}

function renderSimulatorSubtabContent() {
  if (AppState.simulatorTab === 'flashcards') {
    return renderFlashcardsView();
  } else if (AppState.simulatorTab === 'quiz') {
    return renderQuizView();
  } else {
    return renderDsyTimelineView();
  }
}

// ─── SUBMÓDULO A: FLASHCARDS 3D GIRATORIAS ────────────────────────────────────

function renderFlashcardsView() {
  const cards = window.DEFENSE_FLASHCARDS || [];
  const filter = AppState.activeFlashcardFilter;

  const filteredCards = filter === 'ALL' 
    ? cards 
    : cards.filter(c => c.indicator.includes(filter));

  return `
    <div class="flashcards-wrapper">
      <!-- Filtros por Indicador -->
      <div class="fc-filter-bar">
        <span class="fc-filter-label">🎯 Filtrar por Rúbrica:</span>
        <button class="fc-fbtn ${filter === 'ALL' ? 'active' : ''}" onclick="setFlashcardFilter('ALL')">Todas (12)</button>
        <button class="fc-fbtn ${filter === 'IE 2.1.1' ? 'active' : ''}" onclick="setFlashcardFilter('IE 2.1.1')">IE 2.1.1 (Validación 20%)</button>
        <button class="fc-fbtn ${filter === 'IE 2.1.2' ? 'active' : ''}" onclick="setFlashcardFilter('IE 2.1.2')">IE 2.1.2 (M3 7%)</button>
        <button class="fc-fbtn ${filter === 'IE 2.2.2' ? 'active' : ''}" onclick="setFlashcardFilter('IE 2.2.2')">IE 2.2.2 (Flow 22%)</button>
        <button class="fc-fbtn ${filter === 'IE 2.3.2' ? 'active' : ''}" onclick="setFlashcardFilter('IE 2.3.2')">IE 2.3.2 (Room 18%)</button>
        <button class="fc-fbtn ${filter === 'IE 2.4.1' ? 'active' : ''}" onclick="setFlashcardFilter('IE 2.4.1')">IE 2.4.1 (Nativos 7%)</button>
      </div>

      <!-- Barra de controles -->
      <div class="fc-actions-row">
        <span class="fc-counter">Mostrando ${filteredCards.length} tarjetas de estudio</span>
        <button class="btn-fc-action" onclick="flipAllFlashcards()">🔄 Voltear Todas</button>
        <button class="btn-fc-action" onclick="resetFlashcards()">↺ Reiniciar</button>
      </div>

      <!-- Grilla 3D de Flashcards -->
      <div class="flashcards-grid">
        ${filteredCards.map(c => `
          <div class="flashcard-scene" onclick="toggleFlashcard('${c.id}')">
            <div class="flashcard-inner ${AppState.flippedCards[c.id] ? 'is-flipped' : ''}" id="card-inner-${c.id}">
              <!-- Cara Frontal (Pregunta del Docente) -->
              <div class="flashcard-face flashcard-front">
                <div class="fc-front-header">
                  <span class="fc-ind-badge">${c.indicator}</span>
                  <span class="fc-cat-badge">${c.category}</span>
                </div>
                <div class="fc-question-box">
                  <div class="fc-q-icon">❓</div>
                  <div class="fc-question-text">${c.question}</div>
                </div>
                <div class="fc-click-hint">Toca para voltear y ver respuesta 100% ➜</div>
              </div>

              <!-- Cara Posterior (Respuesta 100% Rúbrica) -->
              <div class="flashcard-face flashcard-back">
                <div class="fc-back-header">
                  <span class="fc-check-icon">✅</span>
                  <span class="fc-back-title">Respuesta Modelo 100% Rúbrica</span>
                </div>
                <div class="fc-answer-text">${c.modelAnswer}</div>
                <div class="fc-project-file">
                  <span class="pfile-label">📂 Proyectar en Android Studio:</span>
                  <code>${c.fileToOpen}</code>
                </div>
              </div>
            </div>
          </div>
        `).join('')}
      </div>
    </div>
  `;
}

function setFlashcardFilter(filterName) {
  AppState.activeFlashcardFilter = filterName;
  const container = document.getElementById('sim-subtab-container');
  if (container) container.innerHTML = renderFlashcardsView();
}

function toggleFlashcard(cardId) {
  AppState.flippedCards[cardId] = !AppState.flippedCards[cardId];
  const inner = document.getElementById(`card-inner-${cardId}`);
  if (inner) {
    inner.classList.toggle('is-flipped', AppState.flippedCards[cardId]);
  }
}

function flipAllFlashcards() {
  const cards = window.DEFENSE_FLASHCARDS || [];
  const anyFlipped = Object.values(AppState.flippedCards).some(v => v);
  cards.forEach(c => { AppState.flippedCards[c.id] = !anyFlipped; });
  const container = document.getElementById('sim-subtab-container');
  if (container) container.innerHTML = renderFlashcardsView();
}

function resetFlashcards() {
  AppState.flippedCards = {};
  const container = document.getElementById('sim-subtab-container');
  if (container) container.innerHTML = renderFlashcardsView();
}

// ─── SUBMÓDULO B: QUIZ INTERROGATORIO (10 CASOS) ──────────────────────────────

function renderQuizView() {
  const questions = window.DEFENSE_QUIZ || [];
  const selected = AppState.quizSelectedOptions;
  const answeredCount = Object.keys(selected).length;

  // Calcular puntaje
  let correctCount = 0;
  questions.forEach((q, idx) => {
    if (selected[q.id] === q.correctIndex) correctCount++;
  });
  const scorePercent = questions.length > 0 ? Math.round((correctCount / questions.length) * 100) : 0;

  return `
    <div class="quiz-wrapper">
      <!-- Barra de progreso del Quiz -->
      <div class="quiz-status-card">
        <div class="qstatus-col">
          <div class="qstatus-title">Simulacro de Interrogatorio Oral (10 Casos Trampa)</div>
          <div class="qstatus-desc">Selecciona la respuesta que garantiza el nivel "Muy buen desempeño" ante la comisión.</div>
        </div>
        <div class="qscore-box">
          <div class="qscore-val">${scorePercent}%</div>
          <div class="qscore-label">${correctCount} / ${questions.length} Correctas</div>
        </div>
      </div>

      <!-- Listado de Preguntas -->
      <div class="quiz-questions-list">
        ${questions.map((q, qIdx) => {
          const userChoice = selected[q.id];
          const hasAnswered = userChoice !== undefined;
          const isCorrect = userChoice === q.correctIndex;

          return `
            <div class="quiz-q-card ${hasAnswered ? (isCorrect ? 'q-correct' : 'q-incorrect') : ''}" id="quiz-card-${q.id}">
              <div class="quiz-q-header">
                <span class="quiz-q-num">Pregunta ${qIdx + 1} de ${questions.length}</span>
                <span class="quiz-q-file">📍 <code>${q.fileRef}</code></span>
              </div>
              <div class="quiz-q-title">${q.question}</div>

              <!-- Opciones de Respuesta -->
              <div class="quiz-options-grid">
                ${q.options.map((opt, optIdx) => {
                  let optClass = "quiz-opt-btn";
                  if (hasAnswered) {
                    if (optIdx === q.correctIndex) optClass += " opt-correct";
                    else if (optIdx === userChoice) optClass += " opt-wrong";
                    else optClass += " opt-disabled";
                  }

                  return `
                    <button class="${optClass}" onclick="handleQuizAnswer('${q.id}', ${optIdx})"
                            ${hasAnswered ? 'disabled' : ''}>
                      <span class="opt-letter">${String.fromCharCode(65 + optIdx)}</span>
                      <span class="opt-text">${opt}</span>
                    </button>
                  `;
                }).join('')}
              </div>

              <!-- Retroalimentación Inmediata -->
              ${hasAnswered ? `
                <div class="quiz-feedback-box ${isCorrect ? 'fb-correct' : 'fb-wrong'}">
                  <div class="fb-badge">${isCorrect ? '✅ ¡RESPUESTA CORRECTA (100% RÚBRICA)!' : '❌ RESPUESTA INCORRECTA O INCOMPLETA'}</div>
                  <div class="fb-desc">${q.rubricNote}</div>
                </div>
              ` : ''}
            </div>
          `;
        }).join('')}
      </div>

      <!-- Botón de Reinicio -->
      <div class="quiz-footer-actions">
        <button class="btn-quiz-reset" onclick="resetQuiz()">↺ Reiniciar Examen Completo</button>
      </div>
    </div>
  `;
}

function handleQuizAnswer(qId, optionIdx) {
  if (AppState.quizSelectedOptions[qId] !== undefined) return;
  AppState.quizSelectedOptions[qId] = optionIdx;
  const container = document.getElementById('sim-subtab-container');
  if (container) container.innerHTML = renderQuizView();
}

function resetQuiz() {
  AppState.quizSelectedOptions = {};
  const container = document.getElementById('sim-subtab-container');
  if (container) container.innerHTML = renderQuizView();
}

// ─── SUBMÓDULO C: CRONÓMETRO OFICIAL DE 15 MINUTOS SEGÚN PAUTA DSY1105 ───────

function renderDsyTimelineView() {
  const phases = window.OFFICIAL_TIMELINE_PHASES || [];
  const currentSec = 900 - AppState.dsySecondsRemaining;
  const currentMin = Math.floor(AppState.dsySecondsRemaining / 60);
  const currentSecRem = AppState.dsySecondsRemaining % 60;

  // Determinar fase activa
  let activePhaseObj = phases[0];
  for (const p of phases) {
    if (currentSec >= p.startSeconds && currentSec < p.endSeconds) {
      activePhaseObj = p;
      break;
    }
  }

  const progressPct = ((900 - AppState.dsySecondsRemaining) / 900) * 100;

  return `
    <div class="dsy-timeline-wrapper">
      <!-- Cronómetro Central DSY1105 -->
      <div class="dsy-timer-box" style="--dsy-phase-color: ${activePhaseObj.color}">
        <div class="dsy-timer-header">
          <span class="dsy-badge">PAUTA OFICIAL EVALUACIÓN PARCIAL 3</span>
          <span class="dsy-phase-indicator">FASE ACTUAL: ${activePhaseObj.phase} de 6 — ${activePhaseObj.title}</span>
        </div>

        <div class="dsy-clock-display" id="dsy-clock-display">
          ${String(currentMin).padStart(2, '0')}:${String(currentSecRem).padStart(2, '0')}
        </div>

        <div class="dsy-progress-track">
          <div class="dsy-progress-bar" style="width: ${progressPct}%; background-color: ${activePhaseObj.color}"></div>
        </div>

        <!-- Controles del cronómetro -->
        <div class="dsy-controls-row">
          <button class="btn-dsy btn-dsy-start" onclick="startDsyTimeline()" ${AppState.dsyRunning ? 'disabled' : ''}>
            ▶ ${AppState.dsyPaused ? 'REANUDAR' : 'INICIAR SIMULACRO 15 MIN'}
          </button>
          <button class="btn-dsy btn-dsy-pause" onclick="pauseDsyTimeline()" ${!AppState.dsyRunning ? 'disabled' : ''}>
            ⏸ PAUSAR
          </button>
          <button class="btn-dsy btn-dsy-reset" onclick="resetDsyTimeline()">
            ↺ REINICIAR
          </button>
        </div>
      </div>

      <!-- Cuadro de Mando en Vivo (Qué mostrar y proyectar ahora) -->
      <div class="dsy-live-command-card" style="border-left-color: ${activePhaseObj.color}">
        <div class="command-title">📍 INSTRUCCIÓN EN VIVO PARA ESTE MINUTO:</div>
        <div class="command-grid">
          <div class="cmd-item">
            <span class="cmd-label">📱 Proyectar en Emulador:</span>
            <span class="cmd-val">${activePhaseObj.actionEmulator}</span>
          </div>
          <div class="cmd-item">
            <span class="cmd-label">💻 Archivo a Abrir en Android Studio:</span>
            <span class="cmd-val"><code>${activePhaseObj.fileToProject}</code></span>
          </div>
          <div class="cmd-item full-width">
            <span class="cmd-label">🎙️ Frase Clave de Impacto:</span>
            <span class="cmd-quote">${activePhaseObj.keyStatement}</span>
          </div>
        </div>
      </div>

      <!-- Línea de Tiempo de las 6 Fases Oficiales -->
      <div class="dsy-phases-timeline">
        <div class="timeline-headline">📅 Las 6 Fases Oficiales de la Pauta DSY1105 (32% Ponderación):</div>
        <div class="dsy-phases-list">
          ${phases.map((p, pIdx) => {
            const isCurrent = activePhaseObj.phase === p.phase;
            const isDone = currentSec >= p.endSeconds;

            return `
              <div class="dsy-phase-card ${isCurrent ? 'phase-active' : ''} ${isDone ? 'phase-done' : ''}"
                   onclick="jumpToDsyPhase(${p.phase})" style="--phase-color: ${p.color}">
                <div class="phase-card-top">
                  <span class="phase-num">Fase ${p.phase}</span>
                  <span class="phase-time">${p.timeRange}</span>
                </div>
                <div class="phase-name">${p.title}</div>
                <div class="phase-emulator-hint">${p.actionEmulator.split('→')[0].trim()}...</div>
              </div>
            `;
          }).join('')}
        </div>
      </div>
    </div>
  `;
}

function startDsyTimeline() {
  if (AppState.dsyRunning) return;
  AppState.dsyRunning = true;
  AppState.dsyPaused = false;

  AppState.dsyInterval = setInterval(() => {
    if (AppState.dsySecondsRemaining <= 0) {
      clearInterval(AppState.dsyInterval);
      AppState.dsyRunning = false;
      showToast("⏰ ¡TIEMPO DEFENSA FINALIZADO (15 Minutos)!");
      return;
    }
    AppState.dsySecondsRemaining--;
    const container = document.getElementById('sim-subtab-container');
    if (container && AppState.simulatorTab === 'timeline') {
      container.innerHTML = renderDsyTimelineView();
    }
  }, 1000);

  const container = document.getElementById('sim-subtab-container');
  if (container) container.innerHTML = renderDsyTimelineView();
}

function pauseDsyTimeline() {
  if (!AppState.dsyRunning) return;
  clearInterval(AppState.dsyInterval);
  AppState.dsyRunning = false;
  AppState.dsyPaused = true;
  const container = document.getElementById('sim-subtab-container');
  if (container) container.innerHTML = renderDsyTimelineView();
}

function resetDsyTimeline() {
  clearInterval(AppState.dsyInterval);
  AppState.dsyRunning = false;
  AppState.dsyPaused = false;
  AppState.dsySecondsRemaining = 900;
  const container = document.getElementById('sim-subtab-container');
  if (container) container.innerHTML = renderDsyTimelineView();
}

function jumpToDsyPhase(phaseNum) {
  const p = window.OFFICIAL_TIMELINE_PHASES.find(ph => ph.phase === phaseNum);
  if (p) {
    AppState.dsySecondsRemaining = 900 - p.startSeconds;
    const container = document.getElementById('sim-subtab-container');
    if (container) container.innerHTML = renderDsyTimelineView();
  }
}

// ─── UTILIDADES GLOBALES ─────────────────────────────────────────────────────

function showToast(message) {
  const toast = document.createElement('div');
  toast.className = 'block-transition-toast';
  toast.innerHTML = message;
  document.body.appendChild(toast);
  setTimeout(() => toast.remove(), 3200);
}

function escapeHtml(str) {
  return str
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
    .replace(/"/g, '&quot;')
    .replace(/'/g, '&#039;');
}

// ─── EXPOSICIÓN A WINDOW PARA EVENTOS INLINE EN HTML ─────────────────────────
window.startTimer = startTimer;
window.pauseTimer = pauseTimer;
window.resetTimer = resetTimer;
window.prevBlock = prevBlock;
window.nextBlock = nextBlock;
window.jumpToBlock = jumpToBlock;
window.switchSection = switchSection;
window.selectMvvmLayer = selectMvvmLayer;
window.startJourney = startJourney;
window.goToJourneyStep = goToJourneyStep;
window.nextJourneyStep = nextJourneyStep;
window.prevJourneyStep = prevJourneyStep;
window.resetJourney = resetJourney;
window.selectEntity = selectEntity;
window.selectCodeModule = selectCodeModule;
window.selectNativeResource = selectNativeResource;
window.simulateCameraLaunch = simulateCameraLaunch;
window.simulateGalleryLaunch = simulateGalleryLaunch;
window.simulateCalendarLaunch = simulateCalendarLaunch;
window.selectLiveExercise = selectLiveExercise;
window.copyLiveExerciseCode = copyLiveExerciseCode;
window.switchSimulatorSubtab = switchSimulatorSubtab;
window.setFlashcardFilter = setFlashcardFilter;
window.toggleFlashcard = toggleFlashcard;
window.flipAllFlashcards = flipAllFlashcards;
window.resetFlashcards = resetFlashcards;
window.handleQuizAnswer = handleQuizAnswer;
window.resetQuiz = resetQuiz;
window.startDsyTimeline = startDsyTimeline;
window.pauseDsyTimeline = pauseDsyTimeline;
window.resetDsyTimeline = resetDsyTimeline;
window.jumpToDsyPhase = jumpToDsyPhase;

