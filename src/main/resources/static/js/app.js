// ── Dynamic Task Rows ────────────────────────────────────────
(function () {
    const addTaskBtn = document.getElementById('addTaskBtn');
    const tasksContainer = document.getElementById('tasksContainer');
    const taskTemplate = document.getElementById('taskTemplate');

    if (addTaskBtn && tasksContainer && taskTemplate) {
        addTaskBtn.addEventListener('click', function () {
            const rows = tasksContainer.querySelectorAll('.task-row');
            const idx = rows.length;
            const clone = taskTemplate.content.cloneNode(true);
            // Replace INDEX placeholder
            clone.querySelectorAll('[name]').forEach(el => {
                el.name = el.name.replace('INDEX', idx);
            });
            tasksContainer.appendChild(clone);
            document.getElementById('noTasksMsg') && (document.getElementById('noTasksMsg').style.display = 'none');
        });
    }

    // ── Dynamic Resource Rows ────────────────────────────────
    const addResourceBtn = document.getElementById('addResourceBtn');
    const resourcesContainer = document.getElementById('resourcesContainer');
    const resourceTemplate = document.getElementById('resourceTemplate');

    if (addResourceBtn && resourcesContainer && resourceTemplate) {
        addResourceBtn.addEventListener('click', function () {
            const rows = resourcesContainer.querySelectorAll('.resource-row');
            const idx = rows.length;
            const clone = resourceTemplate.content.cloneNode(true);
            clone.querySelectorAll('[name]').forEach(el => {
                el.name = el.name.replace('INDEX', idx);
            });
            resourcesContainer.appendChild(clone);
        });
    }

    // ── Remove row buttons ───────────────────────────────────
    document.addEventListener('click', function (e) {
        if (e.target.closest('.remove-row')) {
            const row = e.target.closest('.task-row') || e.target.closest('.resource-row');
            if (row) row.remove();
        }
    });

    // ── Mood radio visual feedback ───────────────────────────
    document.querySelectorAll('.mood-radio').forEach(radio => {
        radio.addEventListener('change', function () {
            const parent = this.closest('.d-flex');
            if (!parent) return;
            parent.querySelectorAll('.mood-emoji').forEach(em => {
                em.style.transform = '';
                em.style.background = '';
            });
            const emoji = this.nextElementSibling;
            if (emoji) {
                emoji.style.background = '#EEF2FF';
                emoji.style.transform = 'scale(1.15)';
                emoji.style.boxShadow = '0 0 0 2px #4F46E5';
            }
        });
        // Restore state on page load (for edit form)
        if (radio.checked) radio.dispatchEvent(new Event('change'));
    });
})();

// ── Calendar Grid Builder ────────────────────────────────────
(function () {
    const grid = document.getElementById('calendarGrid');
    if (!grid) return;

    const firstDow = parseInt(grid.dataset.firstDow);  // 1=Mon...7=Sun
    const daysInMonth = parseInt(grid.dataset.days);
    const today = grid.dataset.today;
    const month = grid.dataset.month.padStart(2, '0');
    const year = grid.dataset.year;

    const dataEl = document.getElementById('calendarDataJson');
    let entryMap = {};
    if (dataEl) {
        try { entryMap = JSON.parse(dataEl.textContent).entries || {}; } catch (e) {}
    }

    // Monday = 0 offset; firstDow is 1=Mon so offset = firstDow - 1
    const offset = firstDow - 1;

    let html = '';
    // Empty cells before first day
    for (let i = 0; i < offset; i++) {
        html += '<div class="col"><div class="cal-day empty"></div></div>';
    }

    for (let d = 1; d <= daysInMonth; d++) {
        const dateStr = year + '-' + month + '-' + String(d).padStart(2, '0');
        const status = entryMap[dateStr] ? entryMap[dateStr].toLowerCase() : '';
        const isToday = dateStr === today;
        let cls = 'cal-day';
        if (isToday) cls += ' today';
        if (status) cls += ' ' + status.replace('_', '_');

        let dot = '';
        if (status === 'completed') dot = '<span class="cal-dot bg-success"></span>';
        else if (status === 'in_progress') dot = '<span class="cal-dot bg-warning"></span>';
        else if (status === 'skipped') dot = '<span class="cal-dot bg-danger"></span>';

        html += `<div class="col">
            <div class="${cls}" data-date="${dateStr}" onclick="selectDate('${dateStr}', ${d})">
                ${d}${dot}
            </div>
        </div>`;

        // New row every 7 days
        if ((offset + d) % 7 === 0 && d < daysInMonth) {
            html += '</div><div class="row g-1">';
        }
    }

    grid.innerHTML = html;
})();

function selectDate(dateStr, day) {
    const panel = document.getElementById('dateActions');
    const label = document.getElementById('selectedDateLabel');
    const btn = document.getElementById('logForDateBtn');
    if (!panel) return;
    panel.style.display = 'block';
    label.textContent = 'Selected: ' + dateStr;
    btn.href = '/entry/new?date=' + dateStr;
}
