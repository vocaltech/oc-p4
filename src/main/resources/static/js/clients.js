(function () {
  'use strict';

  const listEl = document.getElementById('client-list');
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

  function buildClientItem(client) {
    const article = document.createElement('article');
    article.className = 'project-item';
    article.innerHTML =
      '<div class="project-item-header">' +
        '<div class="project-item-title">' +
          '<h3>' + escapeHtml(client.nom) + '</h3>' +
        '</div>' +
      '</div>' +
      '<div class="project-item-meta">' +
        '<div class="meta-item">' +
          '<span class="meta-label">Email</span>' +
          '<span class="meta-value">' + escapeHtml(client.email) + '</span>' +
        '</div>' +
        '<div class="meta-item">' +
          '<span class="meta-label">Téléphone</span>' +
          '<span class="meta-value">' + escapeHtml(client.telephone || '—') + '</span>' +
        '</div>' +
        '<div class="meta-item full">' +
          '<span class="meta-label">Adresse</span>' +
          '<span class="meta-value">' + escapeHtml(client.adresseLogement) + '</span>' +
        '</div>' +
      '</div>';
    return article;
  }

  function render(clients) {
    if (!listEl) return;
    listEl.innerHTML = '';
    if (!clients || clients.length === 0) {
      const empty = document.createElement('p');
      empty.className = 'muted empty-state';
      empty.textContent = 'Aucun client pour le moment. Cliquez sur "Créer un client" pour commencer.';
      listEl.appendChild(empty);
      return;
    }
    clients.forEach(function (client) {
      listEl.appendChild(buildClientItem(client));
    });
  }

  async function loadClients() {
    try {
      const response = await fetch('/api/clients');
      if (!response.ok) throw new Error('Chargement échoué');
      const clients = await response.json();
      render(clients);
    } catch (err) {
      render([]);
    }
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
        await loadClients();
      } catch (err) {
        alert('Erreur : ' + err.message);
      }
    });
  }

  if (document.readyState === 'loading') {
    document.addEventListener('DOMContentLoaded', loadClients);
  } else {
    loadClients();
  }
})();