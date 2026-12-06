(function () {
  'use strict';

  const modal = document.getElementById('client-modal');
  const overlay = modal?.querySelector('.modal-overlay');
  const form = document.getElementById('client-form');
  const createBtn = document.getElementById('create-client-btn');
  const cancelBtn = document.getElementById('client-cancel');

  function escapeHtml(value) {
    return String(value ?? '')
      .replace(/&/g, '&amp;')
      .replace(/</g, '&lt;')
      .replace(/>/g, '&gt;')
      .replace(/"/g, '&quot;')
      .replace(/'/g, '&#039;');
  }

  function openModal() {
    if (modal) modal.classList.add('modal--open');
    document.body.style.overflow = 'hidden';
  }

  function closeModal() {
    if (modal) modal.classList.remove('modal--open');
    document.body.style.overflow = '';
    if (form) form.reset();
  }

  async function createClient(payload) {
    const csrfResponse = await fetch('/api/csrf-token');
    const { token, header } = await csrfResponse.json();
    const response = await fetch('/api/clients', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        [header]: token
      },
      credentials: 'same-origin',
      body: JSON.stringify(payload)
    });
    if (!response.ok) {
      const text = await response.text();
      throw new Error(text || 'Création échouée');
    }
    return response.json();
  }

  if (createBtn) createBtn.addEventListener('click', openModal);
  if (cancelBtn) cancelBtn.addEventListener('click', closeModal);
  if (overlay) overlay.addEventListener('click', closeModal);
  document.addEventListener('keydown', function (e) {
    if (e.key === 'Escape' && modal && modal.classList.contains('modal--open')) closeModal();
  });

  if (form) {
    form.addEventListener('submit', async function (e) {
      e.preventDefault();
      const data = new FormData(form);
      const payload = {
        nom: data.get('nom'),
        email: data.get('email'),
        telephone: data.get('telephone') || null,
        adresseLogement: data.get('adresseLogement')
      };
      try {
        await createClient(payload);
        closeModal();
        window.location.reload();
      } catch (err) {
        alert('Erreur : ' + err.message);
      }
    });
  }
})();