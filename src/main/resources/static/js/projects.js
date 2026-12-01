const list = document.getElementById('project-list');

function renderProject(project) {
  const item = document.createElement('article');
  item.className = 'project-item';

  const header = document.createElement('div');
  header.className = 'project-item-header';

  const titleGroup = document.createElement('div');
  titleGroup.className = 'project-item-title';

  const title = document.createElement('h3');
  title.textContent = project.name;

  const editLink = document.createElement('a');
  editLink.className = 'edit-link';
  editLink.href = '/projects/' + project.id + '/update';
  editLink.textContent = 'Modifier';
  editLink.setAttribute('aria-label', 'Modifier le projet');

  titleGroup.append(title, editLink);

  const statusValue = project.status || 'PLANNED';
  const labels = { RECEIVED: 'Reçu', QUALIFIED: 'Qualifié', QUOTATION_SENT: 'Devis envoyé', PLANNED: 'Planifié', REJECTED: 'Rejeté', COMPLETED: 'Terminé' };

  const status = document.createElement('span');
  status.className = 'badge status-' + statusValue.toLowerCase().replaceAll("_", '-');
  status.textContent = labels[statusValue] || statusValue;

  header.append(titleGroup, status);

  const owner = document.createElement('p');
  owner.className = 'muted';
  owner.textContent = 'Client : ' + project.owner;

  const budget = document.createElement('p');
  budget.textContent = 'Budget : ' + project.budget + ' €';

  const description = document.createElement('p');
  description.textContent = 'Description : ' + (project.description || 'À compléter');

  item.append(header, owner, budget, description);
  return item;
}

async function loadProjects() {
  const response = await fetch('/api/projects');
  const projects = await response.json();
  list.innerHTML = '';

  if (!projects.length) {
    list.innerHTML = '<p class="muted empty-state">Aucun projet pour le moment. Cliquez sur "Ajouter un projet" pour commencer.</p>';
    return;
  }

  projects.forEach((project) => list.appendChild(renderProject(project)));
}

await loadProjects();
