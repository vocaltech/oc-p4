(function async () {
  'use strict';

  const modal = document.getElementById('delete-modal');
  const overlay = modal?.querySelector('.modal-overlay');
  const projectNameEl = document.getElementById('delete-project-name');
  const confirmBtn = document.getElementById('delete-confirm');
  const cancelBtn = document.getElementById('delete-cancel');
  let projectIdToDelete = null;
  let triggerElement = null;

  function openModal(projectId, projectName, trigger) {
    projectIdToDelete = projectId;
    triggerElement = trigger;
    if (projectNameEl) projectNameEl.textContent = projectName;
    if (modal) modal.classList.add('modal--open');
    document.body.style.overflow = 'hidden';

    if (cancelBtn) {
      cancelBtn.focus();
    }
  }

  function closeModal() {
    if (modal) modal.classList.remove('modal--open');
    document.body.style.overflow = '';
    projectIdToDelete = null;

    if (triggerElement) {
      triggerElement.focus();
      triggerElement = null;
    }
  }

  async function deleteProject(id) {
    try {
      const resp = await fetch('/api/csrf-token');
      const { token, header } = await resp.json();
      const deleteResp = await fetch(`/api/demandes/${id}`, {
        method: 'DELETE',
        headers: {
          [header]: token
        },
        credentials: 'same-origin'
      });
      if (!deleteResp.ok) {
        const text = await deleteResp.text();
        alert('Erreur : ' + (text || 'Suppression échouée'));
        return;
      }
      closeModal();
      const item = document.querySelector(`.project-item button.delete-link[data-project-id="${id}"]`);
      if (item) item.closest('.project-item').remove();
    } catch (err) {
      alert('Erreur : ' + err.message);
    }
  }

  document.addEventListener('click', function (e) {
    const btn = e.target.closest('button.delete-link');
    if (btn) {
      const id = btn.dataset.projectId;
      const name = btn.dataset.projectName;
      openModal(id, name, btn);
    }
  });

  if (confirmBtn) {
    confirmBtn.addEventListener('click', function () {
      if (projectIdToDelete != null)
        void deleteProject(projectIdToDelete);
    });
  }
  if (cancelBtn) cancelBtn.addEventListener('click', closeModal);
  if (overlay) overlay.addEventListener('click', closeModal);

  document.addEventListener('keydown', function (e) {
    if (!modal?.classList.contains('modal--open')) return;

    if (e.key === 'Escape') {
      closeModal();
      return;
    }

    if (e.key === 'Tab') {
      const focusables = modal.querySelectorAll(
        'button, [href], input, select, textarea, [tabindex]:not([tabindex="-1"])'
      );
      const first = focusables[0];
      const last = focusables[focusables.length - 1];

      if (e.shiftKey) {
        if (document.activeElement === first) {
          e.preventDefault();
          last.focus();
        }
      } else if (document.activeElement === last) {
        e.preventDefault();
        first.focus();
      }
    }
  });

  const headerWrap = document.querySelector('.page-header-sticky');

  if (headerWrap) {
    function setStickyHeaderHeight() {
      document.documentElement.style.setProperty(
        '--sticky-header-height',
        headerWrap.offsetHeight + 'px'
      );
    }
    setStickyHeaderHeight();
    window.addEventListener('resize', setStickyHeaderHeight);
    if (typeof ResizeObserver === 'function') {
      new ResizeObserver(setStickyHeaderHeight).observe(headerWrap);
    }

    const cardEl = headerWrap.nextElementSibling;
    const toolbarEl = cardEl?.querySelector('.card-toolbar');

    if (cardEl) {
      function setCardMaxHeight() {
        const available = window.innerHeight - headerWrap.offsetHeight - 48;
        cardEl.style.setProperty('--card-max-height', Math.max(available, 200) + 'px');
      }

      function setToolbarHeight() {
        if (toolbarEl) {
          document.documentElement.style.setProperty('--toolbar-height', toolbarEl.offsetHeight + 'px');
        }
      }

      setCardMaxHeight();
      setToolbarHeight();
      window.addEventListener('resize', setCardMaxHeight);
      window.addEventListener('resize', setToolbarHeight);

      if (typeof ResizeObserver === 'function') {
        new ResizeObserver(setCardMaxHeight).observe(headerWrap);
        if (toolbarEl) new ResizeObserver(setToolbarHeight).observe(toolbarEl);
      }
    }
  }
})();
