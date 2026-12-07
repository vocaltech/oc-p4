(function async () {
  'use strict';

  const modal = document.getElementById('delete-modal');
  const overlay = modal?.querySelector('.modal-overlay');
  const projectNameEl = document.getElementById('delete-project-name');
  const confirmBtn = document.getElementById('delete-confirm');
  const cancelBtn = document.getElementById('delete-cancel');
  let projectIdToDelete = null;

  function openModal(projectId, projectName) {
    projectIdToDelete = projectId;
    if (projectNameEl) projectNameEl.textContent = projectName;
    if (modal) modal.classList.add('modal--open');
    document.body.style.overflow = 'hidden';
  }

  function closeModal() {
    if (modal) modal.classList.remove('modal--open');
    document.body.style.overflow = '';
    projectIdToDelete = null;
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
      const item = document.querySelector(`.project-item a.delete-link[data-project-id="${id}"]`);
      if (item) item.closest('.project-item').remove();
    } catch (err) {
      alert('Erreur : ' + err.message);
    }
  }

  document.addEventListener('click', function (e) {
    const link = e.target.closest('a.delete-link');
    if (link) {
      e.preventDefault();
      const id = link.dataset.projectId;
      const name = link.dataset.projectName;
      openModal(id, name);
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
    if (e.key === 'Escape' && modal?.classList.contains('modal--open')) closeModal();

    if (e.key === 'Escape') {
      document.querySelectorAll('.help-trigger:focus').forEach(btn => btn.blur());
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