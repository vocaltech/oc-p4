const form = document.getElementById('project-form');
const ownerSelect = document.getElementById('owner');

const loadClients = async () => {
  const response = await fetch('/api/clients');
  const clients = await response.json();
  clients.forEach(client => {
    const option = document.createElement('option');
    option.value = client.id;
    option.text = client.nom;
    ownerSelect.appendChild(option);
  });
};

if (document.readyState === 'loading') {
  document.addEventListener('DOMContentLoaded', loadClients);
} else {
  loadClients();
}

form.addEventListener('submit', async (event) => {
  event.preventDefault();
  const data = new FormData(form);

  const payload = {
    name: data.get('name'),
    description: data.get('description'),
    typeRenovation: data.get('typeRenovation'),
    status: data.get('status'),
    budget: Number(data.get('budget')),
    impact: data.get('impact') || 'Impact estimé à calculer',
    clientId: Number(data.get('owner'))
  };

  const csrfResponse = await fetch('/api/csrf-token');
  const { token, header } = await csrfResponse.json();

  const response = await fetch('/api/demandes', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      [header]: token
    },
    body: JSON.stringify(payload)
  });

  if (response.ok) {
    form.reset();
    window.location.href = '/';
  }
});
